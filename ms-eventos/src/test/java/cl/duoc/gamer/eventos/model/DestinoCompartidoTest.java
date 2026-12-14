package cl.duoc.gamer.eventos.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DestinoCompartidoTest {

    @Test
    void esUnaListaCerradaQueCabeEnLaColumna() {
        assertThat(DestinoCompartido.values()).hasSize(6).allSatisfy(d -> assertThat(d.name().length()).isLessThanOrEqualTo(10));
        assertThatThrownBy(() -> DestinoCompartido.valueOf("OTRA")).isInstanceOf(IllegalArgumentException.class);
    }
}
