package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.soporte.Datos;
import org.junit.jupiter.api.Test;

class FotoResponseTest {

    @Test
    void incluyeElTextoAlternativo() {
        assertThat(FotoResponse.desde(Datos.foto(null, "/img/1.svg", 3))).isEqualTo(new FotoResponse("/img/1.svg", "Foto 3"));
    }
}
