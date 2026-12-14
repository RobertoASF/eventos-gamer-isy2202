package cl.duoc.gamer.eventos.repository;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.Videojuego;
import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class VideojuegoRepositoryTest extends PruebaApi {

    @Autowired
    private VideojuegoRepository repositorio;

    @Test
    void ordenaPorNombre() {
        guardar(Datos.videojuego(9L, "Dota 2"));
        assertThat(repositorio.findAllByOrderByNombreAsc()).extracting(Videojuego::getNombre)
                .containsExactly("Dota 2", "Valorant");
    }
}
