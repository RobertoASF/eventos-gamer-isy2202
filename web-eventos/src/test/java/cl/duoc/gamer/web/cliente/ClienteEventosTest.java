package cl.duoc.gamer.web.cliente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.web.cliente.dto.EventoDetalle;
import cl.duoc.gamer.web.cliente.dto.EventoResumen;
import cl.duoc.gamer.web.cliente.dto.Pagina;
import cl.duoc.gamer.web.modelo.FiltroBusqueda;
import cl.duoc.gamer.web.soporte.ServidorApiFalso;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

class ClienteEventosTest {

    private static final String EVENTO = "{\"id\":1,\"nombre\":\"Copa Ñuble\",\"modalidad\":\"ONLINE\","
            + "\"fechaInicio\":\"2027-01-15T19:30:00\",\"valorEntrada\":5000,\"cupos\":64,\"interesados\":10}";

    private ServidorApiFalso api;
    private ClienteEventos cliente;

    @BeforeEach
    void preparar() throws Exception {
        api = new ServidorApiFalso();
        cliente = new ClienteEventos(RestClient.builder(), api.url());
    }

    @AfterEach
    void cerrar() {
        api.close();
    }

    @Test
    void pideSeisEventosRecientes() {
        api.responder("GET", "/api/eventos/recientes", 200, "[" + EVENTO + "]");
        assertThat(cliente.recientes()).extracting(EventoResumen::nombre).containsExactly("Copa Ñuble");
        assertThat(api.ultima().uri()).isEqualTo("/api/eventos/recientes?limite=6");
    }

    @Test
    void pideCuatroEventosPopulares() {
        api.responder("GET", "/api/eventos/populares", 200, "[" + EVENTO + "]");
        assertThat(cliente.populares()).hasSize(1);
        assertThat(api.ultima().uri()).isEqualTo("/api/eventos/populares?limite=4");
    }

    @Test
    void lasRutasPublicasNoEnvianToken() {
        api.responder("GET", "/api/banners", 200, "[{\"id\":1,\"marca\":\"Logi\",\"titulo\":\"Oferta\"}]");
        assertThat(cliente.banners("INICIO")).singleElement().satisfies(b -> assertThat(b.marca()).isEqualTo("Logi"));
        assertThat(api.ultima().cabeceras()).doesNotContainKey("authorization");
    }

    @Test
    void leeLasOpcionesDelFormularioDeBusqueda() {
        api.responder("GET", "/api/eventos/filtros", 200,
                "{\"videojuegos\":[{\"id\":1,\"nombre\":\"Valorant\"}],\"paises\":[\"Chile\",\"Perú\"]}");
        assertThat(cliente.filtros().paises()).containsExactly("Chile", "Perú");
    }

    @Test
    void laBusquedaCodificaLosValoresYOmiteLosVacios() {
        api.responder("GET", "/api/eventos/buscar", 200,
                "{\"contenido\":[" + EVENTO + "],\"pagina\":2,\"tamano\":9,\"totalElementos\":19,\"totalPaginas\":3}");
        FiltroBusqueda filtro = new FiltroBusqueda();
        filtro.setNombre("  copa&pagina=99 ");
        filtro.setPais("   ");
        filtro.setCiudad("Ñuñoa");
        filtro.setVideojuegoId(3L);
        filtro.setDesde(LocalDate.of(2027, 1, 1));

        Pagina<EventoResumen> pagina = cliente.buscar(filtro, 2);

        assertThat(pagina.contenido()).hasSize(1);
        String uri = api.ultima().uri();
        // El & escrito por el usuario va codificado: no puede agregar otro parametro a la consulta
        assertThat(uri).contains("copa%26pagina%3D99").contains("&pagina=2&tamano=9");
        assertThat(URLDecoder.decode(uri, StandardCharsets.UTF_8)).contains("ciudad=Ñuñoa", "videojuegoId=3",
                "desde=2027-01-01");
        assertThat(uri).doesNotContain("pais=", "modalidad=", "hasta=", "categoriaId=");
    }

    @Test
    void leeLosDestacadosYLosProximosEventos() {
        api.responder("GET", "/api/eventos/destacados", 200, "[" + EVENTO + "]").responder("GET", "/api/eventos/buscar",
                200, "{\"contenido\":[" + EVENTO + "],\"pagina\":0,\"tamano\":24,\"totalElementos\":1,\"totalPaginas\":1}");
        assertThat(cliente.destacados()).hasSize(1);
        assertThat(cliente.proximos()).hasSize(1);
        assertThat(api.ultima().uri()).contains("desde=" + LocalDate.now());
        api.responder("GET", "/api/eventos/buscar", 200, "");
        assertThat(cliente.proximos()).isEmpty();
    }

    @Test
    void elDetalleEnviaElTokenDelUsuario() {
        api.responder("GET", "/api/eventos/1", 200, EVENTO.replaceFirst("\\{", "{\"estacionamiento\":true,"
                + "\"locomocion\":false,\"comida\":true,\"alojamiento\":false,\"editable\":true,"
                + "\"expositores\":[{\"nombre\":\"Ana\",\"tema\":\"Final\"}],\"marcas\":[\"Logi\"],"));
        EventoDetalle detalle = cliente.detalle(1L, "abc");
        assertThat(detalle.esOnline()).isTrue();
        assertThat(detalle.estacionamiento()).isTrue();
        assertThat(detalle.expositores()).extracting("tema").containsExactly("Final");
        assertThat(api.ultima().cabeceras()).containsEntry("authorization", "Bearer abc");
    }

    @Test
    void propagaLosErroresDeLaApi() {
        api.responder("GET", "/api/eventos/2", 401, "{}").responder("GET", "/api/banners", 500, "{}");
        assertThatThrownBy(() -> cliente.detalle(2L, "vencido")).isInstanceOf(HttpClientErrorException.Unauthorized.class);
        assertThatThrownBy(() -> cliente.detalle(99L, "abc")).isInstanceOf(HttpClientErrorException.NotFound.class);
        assertThatThrownBy(() -> cliente.banners("INICIO")).isInstanceOf(HttpServerErrorException.class);
    }
}
