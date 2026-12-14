package cl.duoc.gamer.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import cl.duoc.gamer.web.soporte.Datos;
import cl.duoc.gamer.web.soporte.PruebaWeb;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.ResultActions;

class OpinionControllerTest extends PruebaWeb {

    @Test
    void publicaLaOpinionConElTokenDelUsuario() throws Exception {
        enviar("5", "Excelente organización").andExpect(redirectedUrl("/detalle/1#opiniones"))
                .andExpect(flash().attribute("avisoOpinion", "Tu opinión quedó publicada."));
        verify(clienteInteracciones).guardarOpinion(1L, "token-vale", 5, "Excelente organización");
    }

    @ParameterizedTest
    @CsvSource({"0,Bien,Elige de 1 a 5 estrellas", "6,Bien,Elige de 1 a 5 estrellas", "3,'  ',Escribe un comentario"})
    void unaOpinionInvalidaVuelveConSuMensaje(String puntuacion, String texto, String mensaje) throws Exception {
        enviar(puntuacion, texto).andExpect(flash().attribute("alertaOpinion", mensaje))
                .andExpect(flash().attributeExists("opinionForm"));
        verifyNoInteractions(clienteInteracciones);
    }

    @Test
    void conservaLoEscritoSiLaApiRechazaLaOpinion() throws Exception {
        doThrow(Datos.rechazo(HttpStatus.BAD_REQUEST, "Texto no permitido")).when(clienteInteracciones)
                .guardarOpinion(any(), any(), anyInt(), any());
        enviar("4", "hola").andExpect(flash().attribute("alertaOpinion", "Texto no permitido"))
                .andExpect(flash().attributeExists("opinionForm"));
    }

    @Test
    void eliminaLaOpinionPropia() throws Exception {
        mvc.perform(post("/detalle/1/opiniones/7/eliminar").with(csrf()).with(sesion(Datos.VALE)))
                .andExpect(flash().attribute("avisoOpinion", "El comentario se eliminó."));
        verify(clienteInteracciones).eliminarOpinion(1L, 7L, "token-vale");
    }

    @Test
    void avisaCuandoNoSePuedeEliminarUnaOpinionAjena() throws Exception {
        doThrow(Datos.rechazo(HttpStatus.FORBIDDEN, "Solo el autor puede eliminarlo")).when(clienteInteracciones)
                .eliminarOpinion(1L, 8L, "token-vale");
        mvc.perform(post("/detalle/1/opiniones/8/eliminar").with(csrf()).with(sesion(Datos.VALE)))
                .andExpect(flash().attribute("alertaOpinion", "Solo el autor puede eliminarlo"));
    }

    private ResultActions enviar(String puntuacion, String texto) throws Exception {
        return mvc.perform(post("/detalle/1/opiniones").with(csrf()).with(sesion(Datos.VALE))
                .param("puntuacion", puntuacion).param("texto", texto));
    }
}
