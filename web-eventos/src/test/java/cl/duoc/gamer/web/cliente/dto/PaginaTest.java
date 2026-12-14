package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PaginaTest {

    @ParameterizedTest
    @CsvSource({"0,1,false,false", "0,3,false,true", "1,3,true,true", "2,3,true,false", "0,0,false,false"})
    void sabeSiHayPaginasAntesODespues(int pagina, int total, boolean anterior, boolean siguiente) {
        Pagina<String> actual = new Pagina<>(List.of(), pagina, 9, 0, total);
        assertThat(actual.tieneAnterior()).isEqualTo(anterior);
        assertThat(actual.tieneSiguiente()).isEqualTo(siguiente);
    }
}
