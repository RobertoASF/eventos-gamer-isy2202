package cl.duoc.gamer.web.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.web.cliente.dto.LoginRespuesta;
import cl.duoc.gamer.web.cliente.dto.Perfil;
import cl.duoc.gamer.web.cliente.dto.UsuarioDatos;
import cl.duoc.gamer.web.seguridad.UsuarioSesion;
import cl.duoc.gamer.web.soporte.Datos;
import cl.duoc.gamer.web.soporte.PruebaWeb;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;

class PerfilControllerTest extends PruebaWeb {

    @BeforeEach
    void preparar() {
        when(clienteEventos.filtros()).thenReturn(Datos.filtros());
        when(clienteUsuarios.perfil("token-vale")).thenReturn(new Perfil(2L, "vale", "Valentina Mora",
                "vale@example.com", "USUARIO", "avatar-3", List.of(1L), true, false));
    }

    @Test
    void muestraElPerfilActual() throws Exception {
        mvc.perform(get("/perfil").with(sesion(Datos.VALE))).andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"avatar-3\" checked=\"checked\"")))
                .andExpect(content().string(containsString("Valorant")));
    }

    @Test
    void alCambiarElNombreLaSesionUsaUnTokenNuevo() throws Exception {
        when(clienteUsuarios.renovar("renovacion-vale")).thenReturn(Optional.of(new LoginRespuesta("jwt-2", "Bearer", 900,
                "r-2", new UsuarioDatos(2L, "vale2", "Vale M", "vale@example.com", "USUARIO"))));
        MockHttpSession sesion = (MockHttpSession) mvc.perform(post("/perfil").with(csrf()).with(sesion(Datos.VALE))
                        .param("nombreUsuario", "vale2").param("nombre", "Vale M").param("avatar", "avatar-5")
                        .param("juegos", "1", "4").param("notificarEventos", "true"))
                .andExpect(redirectedUrl("/perfil")).andExpect(flash().attributeExists("aviso"))
                .andReturn().getRequest().getSession();
        verify(clienteUsuarios).actualizarPerfil(eq("token-vale"), argThat(datos -> datos.getJuegos().size() == 2
                && datos.isNotificarEventos() && !datos.isNotificarComunidad()));
        UsuarioSesion actual = (UsuarioSesion) ((SecurityContext) sesion.getAttribute("SPRING_SECURITY_CONTEXT"))
                .getAuthentication().getPrincipal();
        org.assertj.core.api.Assertions.assertThat(actual.nombreUsuario()).isEqualTo("vale2");
    }

    @Test
    void muestraLosErroresSinRenovarElToken() throws Exception {
        doThrow(Datos.rechazo(HttpStatus.BAD_REQUEST, "Datos inválidos", Map.of("avatar", "Elige un avatar")))
                .when(clienteUsuarios).actualizarPerfil(any(), any());
        mvc.perform(post("/perfil").with(csrf()).with(sesion(Datos.VALE)).param("nombre", "Vale"))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("form", "avatar"));
        verify(clienteUsuarios, never()).renovar(anyString());
    }
}
