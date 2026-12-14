package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class MultimediaInfoTest {

    // Los listados no deben cargar los archivos completos en memoria
    @Test
    void noTransportaElContenidoDelArchivo() {
        assertThat(Arrays.stream(MultimediaInfo.class.getRecordComponents()).map(c -> (Object) c.getType()))
                .doesNotContain(byte[].class);
    }
}
