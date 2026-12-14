package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LoginRespuestaTest {

    @Test
    void elTokenNoApareceAlImprimirLaRespuesta() {
        LoginRespuesta respuesta = Json.leer("{\"token\":\"jwt-privado\",\"tipo\":\"Bearer\",\"expiraEnSegundos\":3600,"
                + "\"usuario\":{\"nombreUsuario\":\"vale\"}}", LoginRespuesta.class);
        assertThat(respuesta.token()).isEqualTo("jwt-privado");
        assertThat(respuesta.toString()).contains("vale").doesNotContain("jwt-privado");
    }
}
