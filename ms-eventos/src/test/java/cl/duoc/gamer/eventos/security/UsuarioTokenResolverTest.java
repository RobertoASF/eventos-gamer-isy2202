package cl.duoc.gamer.eventos.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

class UsuarioTokenResolverTest {

    private final UsuarioTokenResolver resolutor = new UsuarioTokenResolver();

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void soloAtiendeParametrosDeTipoUsuarioToken() throws Exception {
        var metodo = getClass().getDeclaredMethod("ejemplo", UsuarioToken.class, String.class);
        assertThat(resolutor.supportsParameter(new MethodParameter(metodo, 0))).isTrue();
        assertThat(resolutor.supportsParameter(new MethodParameter(metodo, 1))).isFalse();
    }

    @Test
    void armaElUsuarioConElTokenDeLaSesion() {
        Jwt jwt = Jwt.withTokenValue("x").header("alg", "HS256").subject("vale").claim("uid", 2).build();
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(jwt, null));
        assertThat(resolutor.resolveArgument(null, null, null, null)).isEqualTo(new UsuarioToken(2L, "vale", "vale", false));
    }

    @Test
    void sinUnTokenNoHayUsuario() {
        assertThatThrownBy(() -> resolutor.resolveArgument(null, null, null, null))
                .isInstanceOf(AuthenticationCredentialsNotFoundException.class);
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("anonimo", null));
        assertThatThrownBy(() -> resolutor.resolveArgument(null, null, null, null))
                .isInstanceOf(AuthenticationCredentialsNotFoundException.class);
    }

    @SuppressWarnings("unused")
    private void ejemplo(UsuarioToken usuario, String texto) {
        // Solo aporta los parametros que revisa la prueba
    }
}
