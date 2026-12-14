package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ErrorApiTest {

    @Test
    void leeElErrorConOSinDetallesEIgnoraLosDemasCampos() {
        ErrorApi error = Json.leer("{\"fecha\":\"2027-01-01T00:00:00\",\"ruta\":\"/api\",\"estado\":400,"
                + "\"mensaje\":\"No válido\",\"detalles\":{\"texto\":\"Obligatorio\"}}", ErrorApi.class);
        assertThat(error.detalles()).containsEntry("texto", "Obligatorio");
        assertThat(Json.leer("{\"estado\":404,\"mensaje\":\"No existe\"}", ErrorApi.class).detalles()).isNull();
    }
}
