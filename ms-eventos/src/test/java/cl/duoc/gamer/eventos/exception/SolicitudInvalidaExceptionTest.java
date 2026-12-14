package cl.duoc.gamer.eventos.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SolicitudInvalidaExceptionTest {

    @Test
    void conservaElMensajeParaLaRespuesta() {
        assertThat(new SolicitudInvalidaException("Debes adjuntar una foto")).hasMessage("Debes adjuntar una foto");
    }
}
