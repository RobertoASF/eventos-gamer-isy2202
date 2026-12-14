package cl.duoc.gamer.eventos.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;

class ComentarioTest extends PruebaApi {

    @Test
    void unComentarioNuevoNoTieneFechaDeEdicion() {
        Comentario comentario = guardar(Datos.comentario(guardarEvento("Copa"), Datos.VALE, 4, Datos.AHORA));
        em.clear();
        Comentario leido = em.find(Comentario.class, comentario.getId());
        assertThat(leido.getFechaEdicion()).isNull();
        assertThat(leido.getUsuario()).isEqualTo("vale");
    }

    @Test
    void laBaseRechazaUnTextoMasLargoQueElPermitido() {
        Comentario comentario = Datos.comentario(guardarEvento("Copa"), Datos.VALE, 4, Datos.AHORA);
        comentario.setTexto("a".repeat(501));
        assertThatThrownBy(() -> guardar(comentario)).isInstanceOf(PersistenceException.class);
    }
}
