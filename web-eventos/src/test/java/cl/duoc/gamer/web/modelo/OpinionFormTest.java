package cl.duoc.gamer.web.modelo;

import static cl.duoc.gamer.web.modelo.ValidacionFormularios.camposConError;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OpinionFormTest {

    @ParameterizedTest
    @CsvSource({"0,false", "1,true", "5,true", "6,false", ",false"})
    void laPuntuacionVaDeUnoACinco(Integer puntuacion, boolean valida) {
        assertThat(camposConError(new OpinionForm(puntuacion, "Bien")).isEmpty()).isEqualTo(valida);
    }

    @Test
    void elComentarioEsObligatorioYTieneUnLargoMaximo() {
        assertThat(camposConError(new OpinionForm(3, "  "))).containsExactly("texto");
        assertThat(camposConError(new OpinionForm(3, "a".repeat(500)))).isEmpty();
        assertThat(camposConError(new OpinionForm(3, "a".repeat(501)))).containsExactly("texto");
    }
}
