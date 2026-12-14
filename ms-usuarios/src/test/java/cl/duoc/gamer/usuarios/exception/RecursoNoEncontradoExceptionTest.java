package cl.duoc.gamer.usuarios.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RecursoNoEncontradoExceptionTest {

    @Test
    void conservaElMensajeParaLaRespuesta() {
        assertThat(new RecursoNoEncontradoException("El usuario ya no existe")).hasMessage("El usuario ya no existe");
    }
}
