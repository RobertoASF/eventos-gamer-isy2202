package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.web.soporte.Datos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EventoDetalleTest {

    @Test
    void reconoceLosEventosOnline() {
        assertThat(Datos.detalle("A", "ONLINE", null).esOnline()).isTrue();
        assertThat(Datos.detalle("A", "PRESENCIAL", null).esOnline()).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"https://discord.gg/abc,true", "http://sitio.cl,false", "javascript:alert(1),false", ",false"})
    void soloMuestraEnlacesSeguros(String enlace, boolean seguro) {
        assertThat(Datos.detalle("A", "ONLINE", enlace).tieneEnlaceSeguro()).isEqualTo(seguro);
    }
}
