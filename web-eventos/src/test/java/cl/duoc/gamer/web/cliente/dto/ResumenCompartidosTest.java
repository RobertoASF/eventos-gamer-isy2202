package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ResumenCompartidosTest {

    @Test
    void leeElTotalPorDestino() {
        ResumenCompartidos resumen = Json.leer("{\"total\":5,\"porDestino\":{\"X\":2,\"SITIO\":3},"
                + "\"compartidoEnSitio\":true}", ResumenCompartidos.class);
        assertThat(resumen.porDestino().values()).extracting(Long::intValue).containsExactlyInAnyOrder(2, 3);
        assertThat(resumen.compartidoEnSitio()).isTrue();
    }
}
