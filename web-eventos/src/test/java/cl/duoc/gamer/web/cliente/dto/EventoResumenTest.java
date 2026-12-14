package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EventoResumenTest {

    @Test
    void leeLaFechaYElValorDeLaEntrada() {
        EventoResumen evento = Json.leer("{\"id\":1,\"nombre\":\"LAN Ñuñoa\",\"fechaInicio\":\"2027-02-01T10:00:00\","
                + "\"valorEntrada\":0,\"interesados\":15}", EventoResumen.class);
        assertThat(evento.fechaInicio().getMonthValue()).isEqualTo(2);
        assertThat(evento.valorEntrada()).isZero();
        assertThat(evento.nombre()).isEqualTo("LAN Ñuñoa");
    }
}
