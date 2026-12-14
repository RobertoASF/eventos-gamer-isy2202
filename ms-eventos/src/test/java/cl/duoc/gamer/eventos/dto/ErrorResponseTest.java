package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.json.JsonMapper;

class ErrorResponseTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void soloIncluyeLosDetallesCuandoExisten() {
        assertThat(mapper.writeValueAsString(ErrorResponse.de(HttpStatus.NOT_FOUND, "No existe", "/api/x")))
                .contains("\"estado\":404").doesNotContain("detalles");
        assertThat(mapper.writeValueAsString(ErrorResponse.de(HttpStatus.BAD_REQUEST, "x", "/api/x", Map.of("texto", "Falta"))))
                .contains("\"detalles\":{\"texto\":\"Falta\"}");
    }
}
