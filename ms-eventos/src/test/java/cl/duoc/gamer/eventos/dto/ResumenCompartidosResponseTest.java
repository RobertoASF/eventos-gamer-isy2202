package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.DestinoCompartido;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class ResumenCompartidosResponseTest {

    @Test
    void elDestinoSeUsaComoClaveDelJson() {
        assertThat(JsonMapper.builder().build().writeValueAsString(
                new ResumenCompartidosResponse(2, Map.of(DestinoCompartido.X, 2L), true)))
                .contains("\"porDestino\":{\"X\":2}", "\"compartidoEnSitio\":true");
    }
}
