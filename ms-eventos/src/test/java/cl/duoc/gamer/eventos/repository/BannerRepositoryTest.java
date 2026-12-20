package cl.duoc.gamer.eventos.repository;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.Banner;
import cl.duoc.gamer.eventos.model.Seccion;
import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class BannerRepositoryTest extends PruebaApi {

    @Autowired
    private BannerRepository repositorio;

    @Test
    void filtraLosInactivosYOrdena() {
        guardar(Datos.banner("B", 2, true));
        guardar(Datos.banner("A", 1, true));
        guardar(Datos.banner("C", 3, false));
        assertThat(repositorio.listarActivos(Seccion.INICIO)).extracting(Banner::getMarca).containsExactly("A", "B");
        assertThat(repositorio.listarActivos(Seccion.DETALLE)).isEmpty();
    }
}
