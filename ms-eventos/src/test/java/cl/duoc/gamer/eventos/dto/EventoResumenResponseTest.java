package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.soporte.Datos;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class EventoResumenResponseTest {

    // El resumen es publico: no puede adelantar datos que solo se muestran con sesion
    @Test
    void elResumenPublicoNoIncluyeElLugarNiElEnlace() {
        EventoResumenResponse resumen = EventoResumenResponse.desde(Datos.eventoConId(1L, "Copa Ñuble"));
        assertThat(resumen.categoria()).isEqualTo("Torneo");
        assertThat(resumen.ciudad()).isEqualTo("Concepción");
        assertThat(JsonMapper.builder().build().writeValueAsString(resumen))
                .doesNotContain("lugar", "enlaceAcceso", "inscripcion");
    }
}
