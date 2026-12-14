package cl.duoc.gamer.eventos.dto;

import static cl.duoc.gamer.eventos.dto.Validacion.camposConError;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ComentarioRequestTest {

    @ParameterizedTest
    @CsvSource({"1,1,0", "5,500,0", "0,10,1", "6,10,1", ",10,1", "3,0,1", "3,501,1"})
    void validaLaPuntuacionYElLargo(Integer puntuacion, int largo, int errores) {
        assertThat(camposConError(new ComentarioRequest(puntuacion, "a".repeat(largo)))).hasSize(errores);
    }
}
