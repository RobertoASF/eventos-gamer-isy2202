package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.DestinoCompartido;
import cl.duoc.gamer.eventos.soporte.Datos;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class CompartidoResponseTest {

    @Test
    void muestraElNombrePublicoPeroNoLaCuenta() {
        CompartidoResponse respuesta = CompartidoResponse.desde(
                Datos.compartido(Datos.eventoConId(1L, "Copa"), Datos.VALE, DestinoCompartido.SITIO, Datos.AHORA));
        assertThat(respuesta.evento().nombre()).isEqualTo("Copa");
        assertThat(JsonMapper.builder().build().writeValueAsString(respuesta)).contains("Valentina Mora")
                .doesNotContain("\"usuario\"", "usuarioId");
    }
}
