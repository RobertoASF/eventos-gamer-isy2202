package cl.duoc.gamer.web.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.web.soporte.Datos;
import cl.duoc.gamer.web.soporte.PruebaWeb;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.client.ResourceAccessException;

class ManejadorErroresWebTest extends PruebaWeb {

    @ParameterizedTest
    @CsvSource({"NOT_FOUND,El evento que buscas no existe", "FORBIDDEN,No tienes permisos"})
    void muestraUnaPaginaPropiaParaCadaRechazo(HttpStatus estado, String mensaje) throws Exception {
        when(clienteEventos.detalle(1L, "token-vale")).thenThrow(Datos.rechazo(estado, null));
        mvc.perform(get("/detalle/1").with(sesion(Datos.VALE))).andExpect(status().is(estado.value()))
                .andExpect(content().string(containsString(mensaje)));
    }

    @Test
    void conElTokenVencidoPideIniciarSesionOtraVez() throws Exception {
        when(clienteEventos.detalle(1L, "token-vale")).thenThrow(Datos.rechazo(HttpStatus.UNAUTHORIZED, null));
        mvc.perform(get("/detalle/1").with(sesion(Datos.VALE))).andExpect(redirectedUrl("/login?expirada"));
    }

    @Test
    void cierraLaSesionSoloSiExiste() {
        ManejadorErroresWeb manejador = new ManejadorErroresWeb();
        MockHttpServletRequest conSesion = new MockHttpServletRequest();
        MockHttpSession sesion = new MockHttpSession();
        conSesion.setSession(sesion);
        assertThat(manejador.tokenRechazado(conSesion)).isEqualTo("redirect:/login?expirada");
        assertThat(sesion.isInvalid()).isTrue();
        assertThat(manejador.tokenRechazado(new MockHttpServletRequest())).isEqualTo("redirect:/login?expirada");
    }

    @Test
    void unIdentificadorInvalidoNoEsUnErrorInterno() throws Exception {
        mvc.perform(get("/detalle/abc").with(sesion(Datos.VALE))).andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("La dirección que abriste no es válida.")));
    }

    @Test
    void siLaApiNoRespondeNoMuestraDetallesInternos() throws Exception {
        when(clienteEventos.banners("INICIO")).thenThrow(new ResourceAccessException("Connection refused: ms-eventos:8082"));
        mvc.perform(get("/")).andExpect(status().isServiceUnavailable())
                .andExpect(content().string(containsString("No pudimos cargar la información")))
                .andExpect(content().string(not(containsString("ms-eventos:8082"))));
    }
}
