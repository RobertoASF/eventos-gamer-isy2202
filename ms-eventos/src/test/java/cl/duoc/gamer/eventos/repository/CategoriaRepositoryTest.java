package cl.duoc.gamer.eventos.repository;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.Categoria;
import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class CategoriaRepositoryTest extends PruebaApi {

    @Autowired
    private CategoriaRepository repositorio;

    @Test
    void ordenaPorNombre() {
        guardar(Datos.categoria(9L, "Convención"));
        assertThat(repositorio.findAllByOrderByNombreAsc()).extracting(Categoria::getNombre)
                .containsExactly("Convención", "Torneo");
    }
}
