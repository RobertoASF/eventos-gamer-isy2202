package cl.duoc.gamer.web.cliente;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.web.modelo.EventoForm;
import cl.duoc.gamer.web.modelo.MarcaForm;
import cl.duoc.gamer.web.modelo.PublicidadForm;
import cl.duoc.gamer.web.soporte.ServidorApiFalso;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class ClientePublicacionesTest {

    private static final String EVENTOS = "/api/eventos";
    private static final String MARCAS = "/api/empresa/marcas";
    private static final String PUBLICIDAD = "/api/empresa/publicidad";

    private ServidorApiFalso api;
    private ClientePublicaciones cliente;

    @BeforeEach
    void preparar() throws Exception {
        api = new ServidorApiFalso();
        cliente = new ClientePublicaciones(RestClient.builder(), api.url());
    }

    @AfterEach
    void cerrar() {
        api.close();
    }

    @Test
    void administraLosEventosPropios() {
        api.responder("GET", EVENTOS + "/mios", 200, "[]").responder("POST", EVENTOS, 201, "{\"id\":5}")
                .responder("PUT", EVENTOS + "/5", 204, "").responder("DELETE", EVENTOS + "/5", 204, "")
                .responder("GET", EVENTOS + "/5/edicion", 200, "{\"nombre\":\"Copa\",\"valorEntrada\":0,\"cupos\":10,"
                        + "\"estacionamiento\":true,\"locomocion\":false,\"comida\":false,\"alojamiento\":false,"
                        + "\"fechaInicio\":\"2027-01-15T19:30:00\",\"expositores\":[{\"nombre\":\"Ana\",\"tema\":\"Final\"}]}");
        assertThat(cliente.misEventos("abc")).isEmpty();
        EventoForm evento = cliente.evento(5L, "abc");
        assertThat(evento.getExpositores()).hasSize(1);
        cliente.guardarEvento(null, "abc", evento);
        revisar("POST", EVENTOS);
        assertThat(api.ultima().cuerpo()).contains("\"fechaInicio\":\"2027-01-15T19:30:00\"", "\"tema\":\"Final\"");
        cliente.guardarEvento(5L, "abc", evento);
        revisar("PUT", EVENTOS + "/5");
        cliente.eliminarEvento(5L, "abc");
        revisar("DELETE", EVENTOS + "/5");
    }

    @Test
    void administraMarcasYPublicidad() {
        api.responder("GET", MARCAS, 200, "[{\"id\":1,\"nombre\":\"Logi\",\"eventos\":[]}]").responder("POST", MARCAS, 201, "{}")
                .responder("PUT", MARCAS + "/1", 200, "{}").responder("DELETE", MARCAS + "/1", 204, "")
                .responder("GET", PUBLICIDAD, 200, "[]").responder("POST", PUBLICIDAD, 201, "{}")
                .responder("DELETE", PUBLICIDAD + "/2", 204, "");
        assertThat(cliente.marcas("abc")).hasSize(1);
        cliente.guardarMarca(1L, "abc", new MarcaForm());
        revisar("PUT", MARCAS + "/1");
        cliente.eliminarMarca(1L, "abc");
        revisar("DELETE", MARCAS + "/1");
        assertThat(cliente.publicidad("abc")).isEmpty();
        cliente.guardarPublicidad(null, "abc", new PublicidadForm());
        revisar("POST", PUBLICIDAD);
        cliente.eliminarPublicidad(2L, "abc");
        revisar("DELETE", PUBLICIDAD + "/2");
    }

    private void revisar(String metodo, String uri) {
        assertThat(api.ultima().metodo()).isEqualTo(metodo);
        assertThat(api.ultima().uri()).isEqualTo(uri);
        assertThat(api.ultima().cabeceras()).containsEntry("authorization", "Bearer abc");
    }
}
