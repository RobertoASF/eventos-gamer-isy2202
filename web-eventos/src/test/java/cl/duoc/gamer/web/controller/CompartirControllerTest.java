package cl.duoc.gamer.web.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.web.soporte.Datos;
import cl.duoc.gamer.web.soporte.PruebaWeb;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class CompartirControllerTest extends PruebaWeb {

    @Test
    void comparteEnElSitioConElMensaje() throws Exception {
        mvc.perform(post("/detalle/1/compartir").with(csrf()).with(sesion(Datos.VALE)).param("mensaje", "¿Quién va?"))
                .andExpect(redirectedUrl("/detalle/1#compartir")).andExpect(flash().attributeExists("avisoCompartir"));
        verify(clienteInteracciones).compartir(1L, "token-vale", "SITIO", "¿Quién va?");
    }

    @Test
    void rechazaUnMensajeDemasiadoLargo() throws Exception {
        mvc.perform(post("/detalle/1/compartir").with(csrf()).with(sesion(Datos.VALE)).param("mensaje", "a".repeat(281)))
                .andExpect(flash().attribute("alertaCompartir", "El mensaje puede tener hasta 280 caracteres"));
        verifyNoInteractions(clienteInteracciones);
    }

    @Test
    void muestraElMotivoSiLaApiLoRechaza() throws Exception {
        doThrow(Datos.rechazo(HttpStatus.BAD_REQUEST, "Ya lo compartiste")).when(clienteInteracciones)
                .compartir(any(), any(), any(), any());
        mvc.perform(post("/detalle/1/compartir").with(csrf()).with(sesion(Datos.VALE)))
                .andExpect(flash().attribute("alertaCompartir", "Ya lo compartiste"));
    }

    @Test
    void registraSoloRedesConocidas() throws Exception {
        mvc.perform(post("/detalle/1/compartir/whatsapp").with(csrf()).with(sesion(Datos.VALE)))
                .andExpect(status().isNoContent());
        verify(clienteInteracciones).compartir(1L, "token-vale", "WHATSAPP", null);
        mvc.perform(post("/detalle/1/compartir/otra-red").with(csrf()).with(sesion(Datos.VALE)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void laComunidadMuestraLoCompartidoSinEjecutarCodigo() throws Exception {
        when(clienteInteracciones.comunidad("token-vale"))
                .thenReturn(List.of(Datos.compartido("Ayelén Ñancupil", "<b>Vamos</b>")));
        mvc.perform(get("/comunidad").with(sesion(Datos.VALE))).andExpect(status().isOk())
                .andExpect(content().string(containsString("Ayelén Ñancupil")))
                .andExpect(content().string(containsString("&lt;b&gt;Vamos")));
    }
}
