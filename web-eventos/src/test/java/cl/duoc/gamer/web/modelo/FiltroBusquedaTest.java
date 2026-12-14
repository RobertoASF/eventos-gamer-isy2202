package cl.duoc.gamer.web.modelo;

import static cl.duoc.gamer.web.modelo.ValidacionFormularios.camposConError;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FiltroBusquedaTest {

    @Test
    void todosLosFiltrosSonOpcionales() {
        assertThat(camposConError(new FiltroBusqueda())).isEmpty();
    }

    @Test
    void rechazaValoresFueraDeLasReglas() {
        FiltroBusqueda filtro = new FiltroBusqueda();
        filtro.setNombre("a".repeat(81));
        filtro.setVideojuegoId(0L);
        filtro.setCategoriaId(-1L);
        filtro.setPais("a".repeat(61));
        filtro.setCiudad("a".repeat(61));
        filtro.setModalidad("online");
        assertThat(camposConError(filtro)).containsExactly("categoriaId", "ciudad", "modalidad", "nombre", "pais",
                "videojuegoId");
    }
}
