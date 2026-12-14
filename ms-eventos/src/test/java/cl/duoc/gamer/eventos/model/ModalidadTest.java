package cl.duoc.gamer.eventos.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ModalidadTest {

    @Test
    void ofreceLasDosModalidadesDelFormulario() {
        assertThat(Modalidad.values()).containsExactly(Modalidad.PRESENCIAL, Modalidad.ONLINE);
    }
}
