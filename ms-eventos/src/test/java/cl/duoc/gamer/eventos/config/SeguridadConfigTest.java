package cl.duoc.gamer.eventos.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.eventos.soporte.ClavesPrueba;
import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import java.security.KeyPair;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;

class SeguridadConfigTest extends PruebaApi {

    @ParameterizedTest
    @ValueSource(strings = {"/api/eventos/recientes", "/api/eventos/populares", "/api/eventos/buscar",
        "/api/eventos/filtros", "/api/banners"})
    void lasRutasPublicasNoPidenToken(String ruta) throws Exception {
        mvc.perform(get(ruta)).andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/eventos/1", "/api/eventos/1/multimedia", "/api/eventos/1/multimedia/1/contenido",
        "/api/eventos/1/comentarios", "/api/eventos/1/compartidos", "/api/compartidos", "/ruta-que-no-existe"})
    void lasRutasPrivadasSinTokenResponden401(String ruta) throws Exception {
        mvc.perform(get(ruta)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Debes iniciar sesión con un token válido"));
    }

    @ParameterizedTest
    @CsvSource({"POST,/api/eventos/1/comentarios", "DELETE,/api/eventos/1/comentarios/1", "POST,/api/eventos/1/compartidos",
        "DELETE,/api/eventos/1/multimedia/1", "POST,/api/eventos/recientes"})
    void nadiePuedeModificarDatosSinToken(String metodo, String ruta) throws Exception {
        mvc.perform(request(HttpMethod.valueOf(metodo), ruta)).andExpect(status().isForbidden());
    }

    @Test
    void conUnTokenValidoSePuedeVerElDetalle() throws Exception {
        Long id = guardarEvento("Copa Ñuble").getId();
        pedir(HttpMethod.GET, "/api/eventos/" + id, Datos.VALE, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Copa Ñuble"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"vencido,ms-usuarios,-3600,false", "otro emisor,otro-servicio,60,false", "otra firma,ms-usuarios,60,true"})
    void unTokenQueNoCumpleLasReglasSeRechaza(String caso, String emisor, long segundos, boolean otraClave)
            throws Exception {
        KeyPair clave = otraClave ? ClavesPrueba.generar() : ClavesPrueba.CLAVES;
        mvc.perform(get("/api/compartidos")
                .header("Authorization", "Bearer " + token(Datos.ADMIN, clave, emisor, segundos)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unTokenInvalidoTampocoSirveParaEscribir() throws Exception {
        mvc.perform(post("/api/eventos/1/comentarios").header("Authorization", "Bearer no-es-un-token"))
                .andExpect(status().isUnauthorized());
    }
}
