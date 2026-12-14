package cl.duoc.gamer.web.cliente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.web.soporte.ServidorApiFalso;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

class ClienteInteraccionesTest {

    private ServidorApiFalso api;
    private ClienteInteracciones cliente;

    @BeforeEach
    void preparar() throws Exception {
        api = new ServidorApiFalso();
        cliente = new ClienteInteracciones(RestClient.builder(), api.url());
    }

    @AfterEach
    void cerrar() {
        // Todas las rutas de interacciones son privadas, por lo tanto siempre llevan el token
        assertThat(api.ultima().cabeceras()).containsEntry("authorization", "Bearer abc");
        api.close();
    }

    @Test
    void listaLasFotosYVideosDelEvento() {
        api.responder("GET", "/api/eventos/1/multimedia", 200, "[{\"id\":5,\"tipo\":\"VIDEO\",\"tamano\":10,\"puedeEliminar\":false}]");
        assertThat(cliente.multimedia(1L, "abc")).singleElement().satisfies(m -> assertThat(m.esVideo()).isTrue());
    }

    @Test
    void subeElArchivoSinReenviarElNombreOriginal() throws Exception {
        api.responder("POST", "/api/eventos/1/multimedia", 201, "{}");
        MockMultipartFile archivo = new MockMultipartFile("archivo", "carnet-12345678.png", "image/png",
                "contenido".getBytes(StandardCharsets.UTF_8));
        cliente.subirMultimedia(1L, "abc", archivo, "Final");
        assertThat(api.ultima().cabeceras().get("content-type")).startsWith("multipart/form-data");
        assertThat(api.ultima().cuerpo()).contains("contenido", "Final", "filename=\"archivo\"")
                .doesNotContain("carnet-12345678");
    }

    @Test
    void subeElArchivoAunqueNoTengaDescripcion() throws Exception {
        api.responder("POST", "/api/eventos/1/multimedia", 201, "{}");
        cliente.subirMultimedia(1L, "abc", new MockMultipartFile("archivo", "x".getBytes()), null);
        assertThat(api.ultima().cuerpo()).contains("name=\"descripcion\"").doesNotContain("null");
    }

    @Test
    void reenviaElRangoSoloCuandoElNavegadorLoPide() {
        api.responder("GET", "/api/eventos/1/multimedia/5/contenido", 206, "video/webm", new byte[] {1, 2, 3},
                Map.of("Content-Range", "bytes 0-2/10"));
        ResponseEntity<byte[]> parte = cliente.contenidoMultimedia(1L, 5L, "abc", "bytes=0-2");
        assertThat(parte.getStatusCode().value()).isEqualTo(206);
        assertThat(parte.getBody()).containsExactly(1, 2, 3);
        assertThat(api.ultima().cabeceras()).containsEntry("range", "bytes=0-2");

        cliente.contenidoMultimedia(1L, 5L, "abc", null);
        assertThat(api.ultima().cabeceras()).doesNotContainKey("range");
    }

    @Test
    void eliminaUnArchivo() {
        api.responder("DELETE", "/api/eventos/1/multimedia/5", 204, "");
        cliente.eliminarMultimedia(1L, 5L, "abc");
        assertThat(api.ultima().metodo()).isEqualTo("DELETE");
        assertThat(api.ultima().uri()).isEqualTo("/api/eventos/1/multimedia/5");
    }

    @Test
    void leeLasOpinionesConSuPromedio() {
        api.responder("GET", "/api/eventos/1/comentarios", 200,
                "{\"promedio\":4.5,\"total\":2,\"comentarios\":[{\"id\":1,\"autor\":\"Íñigo Peña\",\"puntuacion\":5,"
                        + "\"editado\":false,\"propio\":false,\"puedeEliminar\":false}]}");
        assertThat(cliente.opiniones(1L, "abc").comentarios().get(0).autor()).isEqualTo("Íñigo Peña");
    }

    @Test
    void guardaYEliminaUnaOpinion() {
        api.responder("POST", "/api/eventos/1/comentarios", 200, "{}")
                .responder("DELETE", "/api/eventos/1/comentarios/8", 204, "");
        cliente.guardarOpinion(1L, "abc", 5, "¡Buenísimo!");
        assertThat(api.ultima().cuerpo()).contains("\"puntuacion\":5", "¡Buenísimo!");
        cliente.eliminarOpinion(1L, 8L, "abc");
        assertThat(api.ultima().uri()).isEqualTo("/api/eventos/1/comentarios/8");
    }

    @Test
    void comparteConYSinMensaje() {
        api.responder("POST", "/api/eventos/1/compartidos", 201, "{}");
        cliente.compartir(1L, "abc", "SITIO", "Vamos");
        assertThat(api.ultima().cuerpo()).contains("\"destino\":\"SITIO\"", "\"mensaje\":\"Vamos\"");
        cliente.compartir(1L, "abc", "X", null);
        assertThat(api.ultima().cuerpo()).contains("\"destino\":\"X\"", "\"mensaje\":\"\"");
    }

    @Test
    void leeElResumenYLaComunidad() {
        api.responder("GET", "/api/eventos/1/compartidos", 200,
                "{\"total\":3,\"porDestino\":{\"X\":3},\"compartidoEnSitio\":false}")
                .responder("GET", "/api/compartidos", 200, "[{\"id\":1,\"autor\":\"Vale\",\"evento\":{\"id\":1,\"valorEntrada\":0,\"interesados\":2}}]");
        assertThat(cliente.compartidos(1L, "abc").porDestino()).containsEntry("X", 3L);
        assertThat(cliente.comunidad("abc")).hasSize(1);
        assertThat(api.ultima().uri()).isEqualTo("/api/compartidos?limite=20");
    }

    @Test
    void propagaElRechazoPorFaltaDePermisos() {
        api.responder("DELETE", "/api/eventos/1/comentarios/9", 403, "{}");
        assertThatThrownBy(() -> cliente.eliminarOpinion(1L, 9L, "abc"))
                .isInstanceOf(HttpClientErrorException.Forbidden.class);
    }
}
