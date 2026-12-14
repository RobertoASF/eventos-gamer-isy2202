package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CompartidoTest {

    @Test
    void incluyeElEventoCompartido() {
        Compartido compartido = Json.leer("{\"id\":3,\"autor\":\"Vale\",\"destino\":\"SITIO\",\"mensaje\":null,"
                + "\"evento\":{\"id\":1,\"nombre\":\"Copa Ñuble\",\"valorEntrada\":0,\"interesados\":2}}", Compartido.class);
        assertThat(compartido.evento().nombre()).isEqualTo("Copa Ñuble");
        assertThat(compartido.mensaje()).isNull();
    }
}
