package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.TipoMultimedia;
import cl.duoc.gamer.eventos.soporte.Datos;
import org.junit.jupiter.api.Test;

class MultimediaResponseTest {

    @Test
    void elPermisoParaEliminarDependeDeQuienMira() {
        MultimediaInfo info = new MultimediaInfo(1L, Datos.VALE.id(), "Valentina Mora", TipoMultimedia.FOTO, "image/png",
                10, "Final", Datos.AHORA);
        assertThat(MultimediaResponse.desde(info, Datos.VALE).puedeEliminar()).isTrue();
        assertThat(MultimediaResponse.desde(info, Datos.MATI).puedeEliminar()).isFalse();
        assertThat(MultimediaResponse.desde(info, Datos.ADMIN).puedeEliminar()).isTrue();
    }
}
