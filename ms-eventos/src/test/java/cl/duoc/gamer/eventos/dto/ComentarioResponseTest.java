package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.Comentario;
import cl.duoc.gamer.eventos.soporte.Datos;
import org.junit.jupiter.api.Test;

class ComentarioResponseTest {

    private final Comentario comentario = Datos.comentario(Datos.eventoConId(1L, "Copa"), Datos.VALE, 4, Datos.AHORA);

    @Test
    void losPermisosDependenDeQuienMira() {
        assertThat(ComentarioResponse.desde(comentario, Datos.VALE)).matches(c -> c.propio() && c.puedeEliminar());
        assertThat(ComentarioResponse.desde(comentario, Datos.MATI)).matches(c -> !c.propio() && !c.puedeEliminar());
        assertThat(ComentarioResponse.desde(comentario, Datos.ADMIN)).matches(c -> !c.propio() && c.puedeEliminar());
    }

    @Test
    void muestraLaFechaDeEdicionCuandoExiste() {
        assertThat(ComentarioResponse.desde(comentario, Datos.VALE).fecha()).isEqualTo(Datos.AHORA);
        comentario.setFechaEdicion(Datos.AHORA.plusDays(2));
        ComentarioResponse editado = ComentarioResponse.desde(comentario, Datos.VALE);
        assertThat(editado.editado()).isTrue();
        assertThat(editado.fecha()).isEqualTo(Datos.AHORA.plusDays(2));
    }
}
