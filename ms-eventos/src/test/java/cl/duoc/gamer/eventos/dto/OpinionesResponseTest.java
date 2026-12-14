package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class OpinionesResponseTest {

    @Test
    void sinOpinionPropiaElCampoVaNulo() {
        assertThat(JsonMapper.builder().build().writeValueAsString(new OpinionesResponse(0, 0, List.of(), null)))
                .contains("\"promedio\":0.0", "\"miOpinion\":null");
    }
}
