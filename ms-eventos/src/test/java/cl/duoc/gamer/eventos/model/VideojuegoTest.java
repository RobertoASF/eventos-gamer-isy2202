package cl.duoc.gamer.eventos.model;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;

class VideojuegoTest extends PruebaApi {

    @Test
    void elNombreNoSeRepiteYElGeneroEsObligatorio() {
        Videojuego sinGenero = Datos.videojuego(98L, "Otro");
        sinGenero.setGenero(null);
        assertThatThrownBy(() -> guardar(sinGenero)).isInstanceOf(PersistenceException.class);
    }

    @Test
    void elNombreNoSeRepite() {
        Videojuego repetido = Datos.videojuego(99L, "Valorant");
        assertThatThrownBy(() -> guardar(repetido)).isInstanceOf(PersistenceException.class);
    }
}
