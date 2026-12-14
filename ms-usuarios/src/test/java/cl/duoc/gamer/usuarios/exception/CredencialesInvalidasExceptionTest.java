package cl.duoc.gamer.usuarios.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CredencialesInvalidasExceptionTest {

    @Test
    void elMensajeNoIndicaCualDatoFallo() {
        assertThat(new CredencialesInvalidasException()).hasMessage("Usuario o clave incorrectos");
    }
}
