package cl.duoc.gamer.eventos.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.Test;

class BannerControllerTest extends PruebaApi {

    @Test
    void entregaSoloLosAvisosActivosEnOrden() throws Exception {
        guardar(Datos.banner("Segundo", 2, true));
        guardar(Datos.banner("Primero", 1, true));
        guardar(Datos.banner("Apagado", 0, false));
        mvc.perform(get("/api/banners")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].marca").value("Primero")).andExpect(jsonPath("$[1].marca").value("Segundo"));
    }
}
