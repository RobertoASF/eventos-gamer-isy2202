package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.Modalidad;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class FiltrosResponseTest {

    @Test
    void usaLosNombresQueEsperaElSitio() {
        FiltrosResponse filtros = new FiltrosResponse(List.of(new OpcionResponse(1L, "Valorant")), List.of(),
                List.of("Chile"), List.of("Viña del Mar"), List.of(Modalidad.ONLINE));
        assertThat(JsonMapper.builder().build().writeValueAsString(filtros))
                .contains("\"videojuegos\":[{\"id\":1", "\"ciudades\":[\"Viña del Mar\"]", "\"modalidades\":[\"ONLINE\"]");
    }
}
