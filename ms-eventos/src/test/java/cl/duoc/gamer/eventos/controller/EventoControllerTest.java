package cl.duoc.gamer.eventos.controller;

import static org.springframework.http.HttpMethod.GET;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class EventoControllerTest extends PruebaApi {

    @Test
    void lasRutasPublicasEntreganElResumenPeroNoElDetalle() throws Exception {
        guardarEvento("Copa Ñuble");
        for (String ruta : new String[] {"/api/eventos/recientes", "/api/eventos/populares"}) {
            mvc.perform(get(ruta)).andExpect(status().isOk()).andExpect(jsonPath("$[0].nombre").value("Copa Ñuble"))
                    .andExpect(jsonPath("$[0].lugar").doesNotExist());
        }
        mvc.perform(get("/api/eventos/buscar").param("nombre", "copa")).andExpect(jsonPath("$.totalElementos").value(1));
        mvc.perform(get("/api/eventos/filtros")).andExpect(jsonPath("$.ciudades[0]").value("Concepción"));
    }

    @Test
    void elDetalleDeUnEventoInexistenteResponde404() throws Exception {
        pedir(GET, "/api/eventos/999999", Datos.VALE, null).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("No existe el evento con id 999999"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/eventos/recientes?limite=0", "/api/eventos/populares?limite=13",
        "/api/eventos/buscar?tamano=25", "/api/eventos/buscar?pagina=-1", "/api/eventos/recientes?limite=abc"})
    void losLimitesDeLasConsultasEstanAcotados(String ruta) throws Exception {
        mvc.perform(get(ruta)).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @CsvSource({"modalidad,HIBRIDA,El valor no tiene un formato válido", "desde,ayer,El valor no tiene un formato válido",
        "videojuegoId,-1,El videojuego no es válido"})
    void explicaQueFiltroEstaMal(String campo, String valor, String mensaje) throws Exception {
        mvc.perform(get("/api/eventos/buscar").param(campo, valor)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles." + campo).value(mensaje));
    }
}
