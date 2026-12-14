package cl.duoc.gamer.eventos.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AccionNoPermitidaExceptionTest {

    @Test
    void conservaElMensajeParaLaRespuesta() {
        assertThat(new AccionNoPermitidaException("Solo puedes eliminar lo tuyo")).hasMessage("Solo puedes eliminar lo tuyo");
    }
}
