package cl.duoc.gamer.eventos.model;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.Test;

class BannerTest extends PruebaApi {

    @Test
    void unAvisoNuevoQuedaActivo() {
        assertThat(new Banner().isActivo()).isTrue();
    }

    @Test
    void conservaSuOrdenAlGuardarse() {
        Long id = guardar(Datos.banner("Logi", 7, false)).getId();
        em.clear();
        assertThat(em.find(Banner.class, id)).satisfies(b -> {
            assertThat(b.getOrden()).isEqualTo(7);
            assertThat(b.isActivo()).isFalse();
        });
    }
}
