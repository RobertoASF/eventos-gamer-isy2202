package cl.duoc.gamer.usuarios.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CuentaBloqueadaExceptionTest {

    @Test
    void explicaQueHayQueEsperar() {
        assertThat(new CuentaBloqueadaException()).hasMessageContaining("Espera unos minutos");
    }
}
