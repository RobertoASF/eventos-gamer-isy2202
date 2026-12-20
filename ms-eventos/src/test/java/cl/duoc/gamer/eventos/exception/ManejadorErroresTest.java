package cl.duoc.gamer.eventos.exception;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.dto.ErrorResponse;
import org.apache.tomcat.util.http.InvalidParameterException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;

class ManejadorErroresTest {

    private final ManejadorErrores manejador = new ManejadorErrores();
    private final MockHttpServletRequest peticion = new MockHttpServletRequest("GET", "/api/x");

    @Test
    void cadaErrorDelNegocioTieneSuEstado() {
        assertThat(manejador.noEncontrado(new RecursoNoEncontradoException("a"), peticion).getStatusCode().value()).isEqualTo(404);
        assertThat(manejador.invalida(new SolicitudInvalidaException("b"), peticion).getStatusCode().value()).isEqualTo(400);
        assertThat(manejador.noPermitida(new AccionNoPermitidaException("c"), peticion).getStatusCode().value()).isEqualTo(403);
    }

    @Test
    void unaPeticionMalFormadaOSimultaneaNoEsUnErrorInterno() {
        assertThat(manejador.malCodificada(new InvalidParameterException("x"), peticion).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(manejador.simultanea(new OptimisticLockingFailureException("x"), peticion).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void unErrorInternoNoMuestraDetalles() {
        ResponseEntity<Object> respuesta =
                manejador.inesperado(new IllegalStateException("jdbc:mysql://basedatos:3306"), peticion);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(respuesta.getBody().toString()).contains("Ocurrió un error interno").doesNotContain("jdbc");
    }

    @ParameterizedTest
    @CsvSource({"400,La solicitud no es válida", "404,El recurso solicitado no existe",
        "405,El método HTTP no está permitido en esta ruta", "413,El archivo supera el tamaño máximo permitido",
        "415,El tipo de contenido enviado no está permitido", "406,No se pudo procesar la solicitud"})
    void losErroresDeSpringTienenUnMensajeEnEspanol(int estado, String mensaje) {
        ResponseEntity<Object> respuesta = manejador.handleExceptionInternal(new RuntimeException("interno"), null,
                new HttpHeaders(), HttpStatus.valueOf(estado), new ServletWebRequest(peticion));
        ErrorResponse cuerpo = (ErrorResponse) respuesta.getBody();
        assertThat(cuerpo.mensaje()).isEqualTo(mensaje);
        assertThat(cuerpo.ruta()).isEqualTo("/api/x");
    }
}
