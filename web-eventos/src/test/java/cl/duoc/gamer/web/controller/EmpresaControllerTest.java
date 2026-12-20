package cl.duoc.gamer.web.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.web.cliente.dto.Marca;
import cl.duoc.gamer.web.cliente.dto.Opcion;
import cl.duoc.gamer.web.cliente.dto.Publicidad;
import cl.duoc.gamer.web.soporte.Datos;
import cl.duoc.gamer.web.soporte.PruebaWeb;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class EmpresaControllerTest extends PruebaWeb {

    @BeforeEach
    void preparar() {
        when(clienteEventos.proximos()).thenReturn(List.of(Datos.resumen(1L, "Copa Ñuble")));
        when(clientePublicaciones.marcas("token-marca")).thenReturn(List.of(new Marca(3L, "HyperByte", "Periféricos",
                List.of(new Opcion(1L, "Copa Ñuble")))));
        when(clientePublicaciones.publicidad("token-marca")).thenReturn(List.of(new Publicidad(4L, 3L, "HyperByte",
                "Teclados", "Con descuento", "img/banners/diseno-2.svg", List.of("INICIO"), true)));
    }

    @Test
    void unUsuarioSinRolDeEmpresaNoEntraAlPanel() throws Exception {
        mvc.perform(get("/empresa").with(sesion(Datos.VALE))).andExpect(status().isForbidden());
        mvc.perform(post("/empresa/marcas").with(csrf()).with(sesion(Datos.VALE))).andExpect(status().isForbidden());
        verifyNoInteractions(clientePublicaciones);
    }

    @Test
    void elPanelListaMarcasYPublicidad() throws Exception {
        mvc.perform(get("/empresa").with(sesion(Datos.MARCA))).andExpect(status().isOk())
                .andExpect(content().string(containsString("Presente en: Copa Ñuble")))
                .andExpect(content().string(containsString("HyperByte · Activa")));
    }

    @Test
    void abreUnaMarcaYUnAvisoParaEditar() throws Exception {
        mvc.perform(get("/empresa").param("marca", "3").param("aviso", "4").with(sesion(Datos.MARCA)))
                .andExpect(model().attribute("marcaId", 3L)).andExpect(model().attribute("avisoId", 4L))
                .andExpect(content().string(containsString("value=\"2\" checked=\"checked\"")));
        mvc.perform(get("/empresa").param("marca", "99").with(sesion(Datos.MARCA)))
                .andExpect(model().attributeDoesNotExist("marcaId"));
    }

    @Test
    void guardaYEliminaMarcasYPublicidad() throws Exception {
        mvc.perform(post("/empresa/marcas").with(csrf()).with(sesion(Datos.MARCA)).param("nombre", "Nueva")
                .param("eventos", "1")).andExpect(redirectedUrl("/empresa"));
        verify(clientePublicaciones).guardarMarca(isNull(), eq("token-marca"),
                argThat(datos -> datos.getEventos().equals(List.of(1L))));
        mvc.perform(post("/empresa/publicidad").with(csrf()).with(sesion(Datos.MARCA)).param("id", "4")
                .param("secciones", "INICIO", "DETALLE")).andExpect(redirectedUrl("/empresa"));
        verify(clientePublicaciones).guardarPublicidad(eq(4L), eq("token-marca"),
                argThat(datos -> datos.getSecciones().size() == 2));
        mvc.perform(post("/empresa/marcas/eliminar").with(csrf()).with(sesion(Datos.MARCA)).param("id", "3"))
                .andExpect(redirectedUrl("/empresa"));
        verify(clientePublicaciones).eliminarMarca(3L, "token-marca");
        mvc.perform(post("/empresa/publicidad/eliminar").with(csrf()).with(sesion(Datos.MARCA)).param("id", "4"))
                .andExpect(redirectedUrl("/empresa"));
        verify(clientePublicaciones).eliminarPublicidad(4L, "token-marca");
    }

    @Test
    void muestraLosErroresDeCadaFormulario() throws Exception {
        doThrow(Datos.rechazo(HttpStatus.BAD_REQUEST, "Ya tienes una marca con ese nombre")).when(clientePublicaciones)
                .guardarMarca(any(), any(), any());
        mvc.perform(post("/empresa/marcas").with(csrf()).with(sesion(Datos.MARCA)).param("nombre", "HyperByte"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ya tienes una marca con ese nombre")));
        doThrow(Datos.rechazo(HttpStatus.BAD_REQUEST, "Datos inválidos", Map.of("secciones", "Elige una sección")))
                .when(clientePublicaciones).guardarPublicidad(any(), any(), any());
        mvc.perform(post("/empresa/publicidad").with(csrf()).with(sesion(Datos.MARCA)).param("titulo", "x"))
                .andExpect(model().attributeHasFieldErrors("publicidadForm", "secciones"));
    }
}
