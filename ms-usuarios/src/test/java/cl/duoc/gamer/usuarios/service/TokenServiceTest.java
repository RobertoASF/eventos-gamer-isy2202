package cl.duoc.gamer.usuarios.service;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.usuarios.model.Usuario;
import cl.duoc.gamer.usuarios.soporte.Datos;
import cl.duoc.gamer.usuarios.soporte.PruebaApi;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

class TokenServiceTest extends PruebaApi {

    @Autowired
    private TokenService tokenService;
    @Autowired
    private JwtDecoder decodificador;

    @Test
    void elTokenIdentificaAlUsuarioYVenceEnQuinceMinutos() {
        Usuario usuario = Datos.usuario("vale", "Valentina Mora", HASH, Datos.rol(1, "ADMIN"));
        usuario.setId(4L);
        Jwt jwt = decodificador.decode(tokenService.generar(usuario));
        assertThat(jwt.getSubject()).isEqualTo("vale");
        assertThat(jwt.getClaimAsString("iss")).isEqualTo(TokenService.EMISOR);
        assertThat(jwt.<Long>getClaim("uid")).isEqualTo(4L);
        assertThat(jwt.getClaimAsString("rol")).isEqualTo("ADMIN");
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofMinutes(15));
        assertThat(tokenService.segundosValidez()).isEqualTo(900);
    }

    // El contenido de un JWT se puede leer sin la clave, por eso solo lleva lo indispensable
    @Test
    void elTokenNoLlevaLaClaveNiElCorreo() {
        Usuario usuario = Datos.usuario("vale", "Valentina Mora", HASH, Datos.rol(2, "USUARIO"));
        usuario.setId(4L);
        Jwt jwt = decodificador.decode(tokenService.generar(usuario));
        assertThat(jwt.getClaims().keySet()).containsExactlyInAnyOrder("iss", "sub", "iat", "exp", "uid", "nombre", "rol",
                "permisos");
        assertThat(jwt.getClaims().toString()).doesNotContain(HASH, "@eventosgamer.cl");
    }
}
