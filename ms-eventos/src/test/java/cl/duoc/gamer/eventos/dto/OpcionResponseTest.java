package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class OpcionResponseTest {

    @Test
    void seEscribeConIdYNombre() {
        assertThat(JsonMapper.builder().build().writeValueAsString(new OpcionResponse(4L, "Convención")))
                .isEqualTo("{\"id\":4,\"nombre\":\"Convención\"}");
    }
}
