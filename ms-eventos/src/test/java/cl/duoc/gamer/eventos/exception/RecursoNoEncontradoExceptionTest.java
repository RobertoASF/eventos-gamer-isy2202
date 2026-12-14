package cl.duoc.gamer.eventos.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RecursoNoEncontradoExceptionTest {

    @Test
    void conservaElMensajeParaLaRespuesta() {
        assertThat(new RecursoNoEncontradoException("No existe el evento")).hasMessage("No existe el evento");
    }
}
