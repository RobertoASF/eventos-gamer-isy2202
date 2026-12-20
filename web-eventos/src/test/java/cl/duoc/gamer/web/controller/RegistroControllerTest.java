package cl.duoc.gamer.web.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.web.soporte.Datos;
import cl.duoc.gamer.web.soporte.PruebaWeb;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.ResultActions;

class RegistroControllerTest extends PruebaWeb {

    @ParameterizedTest
    @ValueSource(strings = {"/registro", "/registro/empresa"})
    void creaLaCuentaYLlevaAlLogin(String ruta) throws Exception {
        mvc.perform(get(ruta)).andExpect(status().isOk());
        enviar(ruta, "ClaveSegura1", "ClaveSegura1").andExpect(redirectedUrl("/login?registrado"));
        verify(clienteUsuarios).registrar(argThat(datos -> "nueva".equals(datos.getNombreUsuario())),
                eq(ruta.endsWith("empresa")));
    }

    @Test
    void soloElFormularioDeEmpresaPideRut() throws Exception {
        mvc.perform(get("/registro/empresa")).andExpect(content().string(containsString("name=\"rut\"")));
        mvc.perform(get("/registro")).andExpect(content().string(org.hamcrest.Matchers.not(containsString("name=\"rut\""))));
    }

    @Test
    void lasContrasenasDebenCoincidir() throws Exception {
        enviar("/registro", "ClaveSegura1", "Otra").andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("registro", "confirmacion"));
        verifyNoInteractions(clienteUsuarios);
    }

    @Test
    void muestraCadaErrorDeLaApiYNoDevuelveLaContrasena() throws Exception {
        doThrow(Datos.rechazo(HttpStatus.BAD_REQUEST, "Datos inválidos", Map.of("email", "El correo no es válido",
                "otro", "Dato desconocido"))).when(clienteUsuarios).registrar(any(), eq(false));
        enviar("/registro", "ClaveSegura1", "ClaveSegura1").andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("registro", "email"))
                .andExpect(content().string(containsString("El correo no es válido")))
                .andExpect(content().string(containsString("Dato desconocido")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("ClaveSegura1"))));
    }

    @Test
    void avisaCuandoElNombreYaEstaEnUso() throws Exception {
        doThrow(Datos.rechazo(HttpStatus.CONFLICT, "Ese usuario o correo ya está registrado")).when(clienteUsuarios)
                .registrar(any(), eq(false));
        enviar("/registro", "ClaveSegura1", "ClaveSegura1")
                .andExpect(content().string(containsString("Ese usuario o correo ya está registrado")));
    }

    @Test
    void exigeElTokenCsrf() throws Exception {
        mvc.perform(post("/registro")).andExpect(status().isForbidden());
    }

    private ResultActions enviar(String ruta, String clave, String confirmacion) throws Exception {
        return mvc.perform(post(ruta).with(csrf()).param("nombreUsuario", "nueva").param("nombre", "Nueva")
                .param("email", "nueva@example.com").param("password", clave).param("confirmacion", confirmacion));
    }
}
