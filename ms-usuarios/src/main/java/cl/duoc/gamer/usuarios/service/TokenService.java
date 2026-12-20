package cl.duoc.gamer.usuarios.service;

import cl.duoc.gamer.usuarios.model.Usuario;
import cl.duoc.gamer.usuarios.security.Permiso;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    public static final String EMISOR = "ms-usuarios";

    private final JwtEncoder jwtEncoder;
    private final long minutosValidez;

    public TokenService(JwtEncoder jwtEncoder, @Value("${jwt.minutos-validez}") long minutosValidez) {
        this.jwtEncoder = jwtEncoder;
        this.minutosValidez = minutosValidez;
    }

    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer(EMISOR)
                .subject(usuario.getNombreUsuario())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(minutosValidez, ChronoUnit.MINUTES))
                .claim("uid", usuario.getId())
                .claim("nombre", usuario.getNombre())
                .claim("rol", usuario.getRol().getNombre())
                .claim("permisos", Permiso.deRol(usuario.getRol().getNombre()))
                .build();
        JwsHeader cabecera = JwsHeader.with(SignatureAlgorithm.RS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();
    }

    public long segundosValidez() {
        return minutosValidez * 60;
    }
}
