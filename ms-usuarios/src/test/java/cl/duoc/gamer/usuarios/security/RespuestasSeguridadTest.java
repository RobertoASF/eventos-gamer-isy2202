package cl.duoc.gamer.usuarios.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import tools.jackson.databind.json.JsonMapper;

class RespuestasSeguridadTest {

    private final RespuestasSeguridad respuestas = new RespuestasSeguridad(JsonMapper.builder().build());
    private final MockHttpServletRequest peticion = new MockHttpServletRequest("GET", "/api/usuarios/perfil");
    private final MockHttpServletResponse respuesta = new MockHttpServletResponse();

    @Test
    void sinSesionResponde401SinElMotivoInterno() throws Exception {
        respuestas.commence(peticion, respuesta, new BadCredentialsException("firma HS256 incorrecta"));
        assertThat(respuesta.getStatus()).isEqualTo(401);
        assertThat(respuesta.getContentType()).startsWith("application/json");
        assertThat(respuesta.getContentAsString()).contains("/api/usuarios/perfil").doesNotContain("HS256");
    }

    @Test
    void sinPermisosResponde403() throws Exception {
        respuestas.handle(peticion, respuesta, new AccessDeniedException("x"));
        assertThat(respuesta.getStatus()).isEqualTo(403);
        assertThat(respuesta.getContentAsString()).contains("No tienes permisos para esta acción");
    }
}
