package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.web.soporte.Datos;
import org.junit.jupiter.api.Test;

class MultimediaTest {

    @Test
    void distingueVideosDeFotos() {
        assertThat(Datos.multimedia(1L, "VIDEO").esVideo()).isTrue();
        assertThat(Datos.multimedia(1L, "FOTO").esVideo()).isFalse();
    }
}
