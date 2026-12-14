package cl.duoc.gamer.web.cliente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import cl.duoc.gamer.web.soporte.Datos;
import cl.duoc.gamer.web.soporte.ServidorApiFalso;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

class MensajesApiTest {

    private static final String GENERICO = "No pudimos guardar los cambios. Revisa los datos e intenta de nuevo.";

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "{\"estado\":400,\"mensaje\":\"Datos no válidos\",\"detalles\":{\"texto\":\"Muy largo\"}} | Muy largo",
        "{\"estado\":400,\"mensaje\":\"Datos no válidos\",\"detalles\":{}}                        | Datos no válidos",
        "{\"estado\":400,\"mensaje\":\"Tipo no permitido\"}                                       | Tipo no permitido",
        "{\"estado\":400}                          | No pudimos guardar los cambios. Revisa los datos e intenta de nuevo.",
        "<html>Error de nginx</html>               | No pudimos guardar los cambios. Revisa los datos e intenta de nuevo."
    })
    void eligeElMensajeMasPrecisoDeLaRespuesta(String cuerpo, String esperado) throws Exception {
        try (ServidorApiFalso api = new ServidorApiFalso()) {
            api.responder("GET", "/x", 400, cuerpo);
            RestClient cliente = RestClient.create(api.url());
            HttpClientErrorException ex = catchThrowableOfType(HttpClientErrorException.class,
                    () -> cliente.get().uri("/x").retrieve().toBodilessEntity());
            assertThat(MensajesApi.de(ex)).isEqualTo(esperado);
        }
    }

    @Test
    void explicaQueElArchivoEsMuyGrande() {
        assertThat(MensajesApi.de(Datos.rechazo(HttpStatus.CONTENT_TOO_LARGE, null))).contains("tamaño máximo");
    }

    @Test
    void sinCuerpoUsaElMensajeGenerico() {
        assertThat(MensajesApi.de(Datos.rechazo(HttpStatus.BAD_REQUEST, null))).isEqualTo(GENERICO);
    }
}
