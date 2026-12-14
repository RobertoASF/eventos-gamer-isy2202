package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FotoTest {

    @Test
    void conservaLaDescripcionQueSeUsaComoTextoAlternativo() {
        assertThat(Json.leer("{\"url\":\"/img/a.svg\",\"descripcion\":\"Público en la final\"}", Foto.class))
                .isEqualTo(new Foto("/img/a.svg", "Público en la final"));
    }
}
