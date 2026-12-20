package cl.duoc.gamer.web.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.web.modelo.EventoForm;
import cl.duoc.gamer.web.soporte.Datos;
import cl.duoc.gamer.web.soporte.PruebaWeb;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

class PublicacionControllerTest extends PruebaWeb {

    @BeforeEach
    void preparar() {
        when(clienteEventos.filtros()).thenReturn(Datos.filtros());
    }

    @Test
    void listaLosEventosPropios() throws Exception {
        when(clientePublicaciones.misEventos("token-vale")).thenReturn(List.of(Datos.resumen(5L, "Copa <b>Ñuble</b>")));
        mvc.perform(get("/mis-eventos").with(sesion(Datos.VALE))).andExpect(status().isOk())
                .andExpect(content().string(containsString("Copa &lt;b&gt;Ñuble&lt;/b&gt;")))
                .andExpect(content().string(containsString("/mis-eventos/5/editar")));
    }

    @Test
    void publicaUnEventoSinLasFilasVacias() throws Exception {
        mvc.perform(get("/publicar").with(sesion(Datos.VALE))).andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"expositores[4].tema\"")));
        mvc.perform(formulario("/publicar")).andExpect(redirectedUrl("/mis-eventos"));
        verify(clientePublicaciones).guardarEvento(isNull(), eq("token-vale"), argThat(datos ->
                datos.getExpositores().size() == 1 && datos.isEstacionamiento() && !datos.isComida()
                        && datos.getFechaInicio().equals(Datos.FECHA)));
    }

    @Test
    void editaYEliminaUnEvento() throws Exception {
        EventoForm guardado = new EventoForm();
        guardado.setNombre("Copa Ñuble");
        guardado.setFechaInicio(Datos.FECHA);
        when(clientePublicaciones.evento(5L, "token-vale")).thenReturn(guardado);
        mvc.perform(get("/mis-eventos/5/editar").with(sesion(Datos.VALE))).andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"2027-01-15T19:30\"")));
        mvc.perform(formulario("/mis-eventos/5/editar")).andExpect(redirectedUrl("/mis-eventos"));
        verify(clientePublicaciones).guardarEvento(eq(5L), eq("token-vale"), any());
        mvc.perform(post("/mis-eventos/5/eliminar").with(csrf()).with(sesion(Datos.VALE)))
                .andExpect(redirectedUrl("/mis-eventos"));
        verify(clientePublicaciones).eliminarEvento(5L, "token-vale");
    }

    @Test
    void muestraLosErroresJuntoACadaCampo() throws Exception {
        doThrow(Datos.rechazo(HttpStatus.BAD_REQUEST, "Datos inválidos", Map.of("expositores[0].tema",
                "El tema del expositor es obligatorio"))).when(clientePublicaciones).guardarEvento(any(), any(), any());
        mvc.perform(formulario("/publicar")).andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "expositores[0].tema"))
                .andExpect(content().string(containsString("El tema del expositor es obligatorio")));
    }

    @Test
    void unaFechaMalEscritaNoLlegaALaApi() throws Exception {
        mvc.perform(post("/publicar").with(csrf()).with(sesion(Datos.VALE)).param("fechaInicio", "mañana"))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("form", "fechaInicio"));
        verify(clientePublicaciones, never()).guardarEvento(any(), any(), any());
    }

    @Test
    void unEventoAjenoRespondeAccesoDenegado() throws Exception {
        when(clientePublicaciones.evento(9L, "token-vale")).thenThrow(Datos.rechazo(HttpStatus.FORBIDDEN, "No es tuyo"));
        mvc.perform(get("/mis-eventos/9/editar").with(sesion(Datos.VALE))).andExpect(status().isForbidden());
        doThrow(Datos.rechazo(HttpStatus.FORBIDDEN, "No es tuyo")).when(clientePublicaciones)
                .guardarEvento(eq(9L), any(), any());
        mvc.perform(formulario("/mis-eventos/9/editar")).andExpect(status().isForbidden());
    }

    private static MockHttpServletRequestBuilder formulario(String ruta) {
        return post(ruta).with(csrf()).with(sesion(Datos.VALE)).param("nombre", "Copa")
                .param("fechaInicio", "2027-01-15T19:30").param("estacionamiento", "true")
                .param("expositores[0].nombre", "Ana").param("expositores[0].tema", "Final")
                .param("expositores[1].nombre", "").param("expositores[1].tema", " ");
    }
}
