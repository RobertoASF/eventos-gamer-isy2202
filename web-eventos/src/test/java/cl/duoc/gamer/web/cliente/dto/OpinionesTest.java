package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OpinionesTest {

    @ParameterizedTest
    @CsvSource({"0,0", "3.4,3", "3.5,4", "5,5"})
    void redondeaElPromedioParaDibujarLasEstrellas(double promedio, int estrellas) {
        assertThat(new Opiniones(promedio, 1, List.of(), null).estrellasPromedio()).isEqualTo(estrellas);
    }
}
