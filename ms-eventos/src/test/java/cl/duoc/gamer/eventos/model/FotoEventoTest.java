package cl.duoc.gamer.eventos.model;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;

class FotoEventoTest extends PruebaApi {

    // La descripcion es el texto alternativo de la imagen, lo necesitan quienes usan lector de pantalla
    @Test
    void laDescripcionEsObligatoria() {
        FotoEvento foto = Datos.foto(guardarEvento("Copa"), "/img/1.svg", 1);
        foto.setDescripcion(null);
        assertThatThrownBy(() -> guardar(foto)).isInstanceOf(PersistenceException.class);
    }
}
