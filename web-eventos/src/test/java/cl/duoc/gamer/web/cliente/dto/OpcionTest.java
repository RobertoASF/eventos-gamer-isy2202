package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OpcionTest {

    @Test
    void seLeeDesdeElJson() {
        assertThat(Json.leer("{\"id\":4,\"nombre\":\"Convención\"}", Opcion.class)).isEqualTo(new Opcion(4L, "Convención"));
    }
}
