package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LoginSolicitudTest {

    @Test
    void laClaveViajaEnElJsonPeroNoSeImprime() {
        LoginSolicitud solicitud = new LoginSolicitud("vale", "mi-clave");
        assertThat(Json.escribir(solicitud)).contains("\"password\":\"mi-clave\"");
        assertThat(solicitud.toString()).contains("vale").doesNotContain("mi-clave");
    }
}
