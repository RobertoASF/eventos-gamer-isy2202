package cl.duoc.gamer.usuarios.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.json.JsonMapper;

class ErrorResponseTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void omiteLosDetallesCuandoNoHay() {
        String json = mapper.writeValueAsString(ErrorResponse.de(HttpStatus.NOT_FOUND, "No existe", "/api/x"));
        assertThat(json).contains("\"estado\":404", "\"ruta\":\"/api/x\"").doesNotContain("detalles");
    }

    @Test
    void incluyeElCampoQueFallo() {
        ErrorResponse error = ErrorResponse.de(HttpStatus.BAD_REQUEST, "No válido", "/api/x", Map.of("password", "Falta"));
        assertThat(mapper.writeValueAsString(error)).contains("\"detalles\":{\"password\":\"Falta\"}");
        assertThat(error.fecha()).isNotNull();
    }
}
