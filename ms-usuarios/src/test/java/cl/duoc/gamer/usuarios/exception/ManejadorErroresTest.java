package cl.duoc.gamer.usuarios.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.usuarios.dto.ErrorResponse;
import cl.duoc.gamer.usuarios.soporte.PruebaApi;
import org.apache.tomcat.util.http.InvalidParameterException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;

class ManejadorErroresTest extends PruebaApi {

    private final ManejadorErrores manejador = new ManejadorErrores();
    private final MockHttpServletRequest peticion = new MockHttpServletRequest("GET", "/api/x");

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

    @Test
    void cadaErrorDeSpringTieneUnMensajeEnEspanol() throws Exception {
        mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{mal"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensaje").value("La solicitud no es válida"));
        mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.TEXT_PLAIN).content("hola"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.mensaje").value("El tipo de contenido no es compatible, usa application/json"));
        mvc.perform(get("/no-existe").with(jwt())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El recurso solicitado no existe"));
        mvc.perform(post("/api/usuarios/perfil").with(csrf()).with(jwt())).andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.mensaje").value("El método HTTP no está permitido en esta ruta"));
    }

    @Test
    void losDemasEstadosUsanUnMensajeGeneral() {
        ResponseEntity<Object> respuesta = manejador.handleExceptionInternal(new RuntimeException("x"), null,
                new HttpHeaders(), HttpStatus.NOT_ACCEPTABLE, new ServletWebRequest(peticion));
        assertThat(((ErrorResponse) respuesta.getBody()).mensaje()).isEqualTo("No se pudo procesar la solicitud");
    }
}
