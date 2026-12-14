package cl.duoc.gamer.eventos.controller;

import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CompartidoControllerTest extends PruebaApi {

    private String ruta;

    @BeforeEach
    void preparar() {
        ruta = "/api/eventos/" + guardarEvento("Copa Ñuble").getId() + "/compartidos";
    }

    @Test
    void compartirEnElSitioLoPublicaEnLaComunidad() throws Exception {
        pedir(POST, ruta, Datos.VALE, "{\"destino\":\"SITIO\",\"mensaje\":\"¿Quién va?\"}").andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.compartidoEnSitio").value(true));
        pedir(GET, "/api/compartidos", Datos.MATI, null).andExpect(jsonPath("$[0].mensaje").value("¿Quién va?"))
                .andExpect(jsonPath("$[0].evento.nombre").value("Copa Ñuble"))
                .andExpect(jsonPath("$[0].usuarioId").doesNotExist());
    }

    @Test
    void compartirEnUnaRedSoloSumaAlResumen() throws Exception {
        pedir(POST, ruta, Datos.VALE, "{\"destino\":\"WHATSAPP\",\"mensaje\":\"privado\"}").andExpect(status().isOk());
        pedir(GET, ruta, Datos.VALE, null).andExpect(jsonPath("$.porDestino.WHATSAPP").value(1))
                .andExpect(jsonPath("$.compartidoEnSitio").value(false));
        pedir(GET, "/api/compartidos", Datos.VALE, null).andExpect(jsonPath("$.length()").value(0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"destino\":\"OTRA\"}"})
    void rechazaUnDestinoDesconocido(String json) throws Exception {
        pedir(POST, ruta, Datos.VALE, json).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 31})
    void elLimiteDeLaComunidadEstaAcotado(int limite) throws Exception {
        pedir(GET, "/api/compartidos?limite=" + limite, Datos.VALE, null).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.limite").exists());
    }
}
