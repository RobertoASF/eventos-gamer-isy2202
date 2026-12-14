package cl.duoc.gamer.eventos.model;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.Test;

class MultimediaTest extends PruebaApi {

    @Test
    void conservaElArchivoYSuAutor() {
        Multimedia video = guardar(Datos.multimedia(guardarEvento("Copa"), Datos.MATI, new byte[] {1, -1, 0}));
        em.clear();
        Multimedia leido = em.find(Multimedia.class, video.getId());
        assertThat(leido.getContenido()).containsExactly(1, -1, 0);
        assertThat(leido.getTamano()).isEqualTo(3);
        assertThat(leido.getUsuario()).isEqualTo("mati");
    }
}
