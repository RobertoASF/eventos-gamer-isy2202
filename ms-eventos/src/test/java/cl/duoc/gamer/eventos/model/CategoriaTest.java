package cl.duoc.gamer.eventos.model;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;

class CategoriaTest extends PruebaApi {

    @Test
    void elNombreNoSeRepite() {
        Categoria repetida = Datos.categoria(99L, "Torneo");
        assertThatThrownBy(() -> guardar(repetida)).isInstanceOf(PersistenceException.class);
    }
}
