package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ComentarioTest {

    @Test
    void conservaLosPermisosQueInformaLaApi() {
        Comentario comentario = Json.leer("{\"id\":7,\"autor\":\"Íñigo Peña\",\"puntuacion\":4,\"texto\":\"Bien\","
                + "\"fecha\":\"2027-01-15T19:30:00\",\"editado\":false,\"propio\":false,\"puedeEliminar\":true}",
                Comentario.class);
        assertThat(comentario.propio()).isFalse();
        assertThat(comentario.puedeEliminar()).isTrue();
        assertThat(comentario.fecha()).isEqualTo(LocalDateTime.of(2027, 1, 15, 19, 30));
    }
}
