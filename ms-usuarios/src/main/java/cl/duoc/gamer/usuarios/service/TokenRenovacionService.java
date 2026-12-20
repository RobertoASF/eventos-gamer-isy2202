package cl.duoc.gamer.usuarios.service;

import cl.duoc.gamer.usuarios.exception.RenovacionInvalidaException;
import cl.duoc.gamer.usuarios.model.TokenRenovacion;
import cl.duoc.gamer.usuarios.model.Usuario;
import cl.duoc.gamer.usuarios.repository.TokenRenovacionRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Tokens de renovacion de un solo uso. Cada renovacion entrega uno nuevo de la misma familia.
// Si llega uno que ya se uso, alguien lo copio: se elimina la familia y esa sesion termina
@Slf4j
@Service
public class TokenRenovacionService {

    private static final int BYTES_TOKEN = 32;

    private final TokenRenovacionRepository repository;
    private final long horasValidez;
    private final SecureRandom aleatorio = new SecureRandom();

    public TokenRenovacionService(TokenRenovacionRepository repository,
            @Value("${jwt.horas-renovacion}") long horasValidez) {
        this.repository = repository;
        this.horasValidez = horasValidez;
    }

    public record Renovado(Usuario usuario, String token) {
    }

    @Transactional
    public String emitir(Usuario usuario) {
        LocalDateTime ahora = LocalDateTime.now();
        repository.eliminarVencidos(ahora);
        return guardar(usuario, UUID.randomUUID().toString(), ahora.plusHours(horasValidez));
    }

    // La excepcion no deshace la transaccion, asi la familia queda eliminada
    @Transactional(noRollbackFor = RenovacionInvalidaException.class)
    public Renovado renovar(String token) {
        TokenRenovacion actual = repository.findByHash(hash(token)).orElseThrow(RenovacionInvalidaException::new);
        Usuario usuario = actual.getUsuario();
        boolean primerUso = repository.marcarUsado(actual.getId()) == 1;
        if (!primerUso) {
            log.warn("Token de renovacion reutilizado: se cierra la sesion del usuario id {}", usuario.getId());
        }
        if (!primerUso || !usuario.isActivo() || actual.getExpira().isBefore(LocalDateTime.now())) {
            repository.eliminarFamilia(actual.getFamilia());
            throw new RenovacionInvalidaException();
        }
        // Conserva el vencimiento del inicio de sesion: renovar no alarga la sesion para siempre
        return new Renovado(usuario, guardar(usuario, actual.getFamilia(), actual.getExpira()));
    }

    @Transactional
    public void revocar(String token) {
        repository.findByHash(hash(token)).ifPresent(actual -> repository.eliminarFamilia(actual.getFamilia()));
    }

    private String guardar(Usuario usuario, String familia, LocalDateTime expira) {
        byte[] bytes = new byte[BYTES_TOKEN];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        TokenRenovacion nuevo = new TokenRenovacion();
        nuevo.setUsuario(usuario);
        nuevo.setFamilia(familia);
        nuevo.setHash(hash(token));
        nuevo.setExpira(expira);
        repository.save(nuevo);
        return token;
    }

    static String hash(String token) {
        try {
            byte[] resumen = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumen);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
