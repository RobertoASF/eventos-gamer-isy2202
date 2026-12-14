package cl.duoc.gamer.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.web.soporte.Datos;
import cl.duoc.gamer.web.soporte.PruebaWeb;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

class MultimediaControllerTest extends PruebaWeb {

    private static final MockMultipartFile FOTO =
            new MockMultipartFile("archivo", "foto.png", "image/png", new byte[] {1, 2, 3});

    @Test
    void subeLaFotoDelUsuario() throws Exception {
        subir(FOTO, "Final").andExpect(redirectedUrl("/detalle/1#multimedia"))
                .andExpect(flash().attribute("avisoMultimedia", "El archivo se agregó al evento."));
        verify(clienteInteracciones).subirMultimedia(eq(1L), eq("token-vale"), any(), eq("Final"));
    }

    @Test
    void pideElegirUnArchivo() throws Exception {
        subir(new MockMultipartFile("archivo", new byte[0]), "").andExpect(alerta("Elige una foto o un video para subir."));
        mvc.perform(post("/detalle/1/multimedia").with(csrf()).with(sesion(Datos.VALE)))
                .andExpect(alerta("Elige una foto o un video para subir."));
        verifyNoInteractions(clienteInteracciones);
    }

    @Test
    void limitaElLargoDeLaDescripcion() throws Exception {
        subir(FOTO, "a".repeat(121)).andExpect(alerta("La descripción puede tener hasta 120 caracteres."));
        verifyNoInteractions(clienteInteracciones);
        subir(FOTO, "a".repeat(120)).andExpect(flash().attributeExists("avisoMultimedia"));
    }

    @Test
    void explicaPorQueSeRechazoElArchivo() throws Exception {
        fallarSubida(Datos.rechazo(HttpStatus.BAD_REQUEST, "Solo se aceptan JPEG y PNG"));
        subir(FOTO, "").andExpect(alerta("Solo se aceptan JPEG y PNG"));
        fallarSubida(Datos.rechazo(HttpStatus.CONTENT_TOO_LARGE, null));
        subir(FOTO, "").andExpect(alerta("El archivo supera el tamaño máximo permitido."));
        fallarSubida(new IOException("disco"));
        subir(FOTO, "").andExpect(alerta("No se pudo leer el archivo. Intenta de nuevo."));
    }

    @Test
    void losDemasErroresLleganAlManejadorGeneral() throws Exception {
        fallarSubida(Datos.rechazo(HttpStatus.NOT_FOUND, null));
        subir(FOTO, "").andExpect(status().isNotFound());
    }

    @Test
    void entregaElVideoPorPartesYSinPoderEjecutarse() throws Exception {
        when(clienteInteracciones.contenidoMultimedia(1L, 6L, "token-vale", "bytes=0-2"))
                .thenReturn(ResponseEntity.status(206).header("Content-Type", "video/webm")
                        .header("Content-Range", "bytes 0-2/10").header("X-Interno", "no").body(new byte[] {1, 2, 3}));
        mvc.perform(get("/detalle/1/multimedia/6").header("Range", "bytes=0-2").with(sesion(Datos.VALE)))
                .andExpect(status().isPartialContent()).andExpect(content().bytes(new byte[] {1, 2, 3}))
                .andExpect(header().string("Content-Range", "bytes 0-2/10"))
                .andExpect(header().string("Content-Security-Policy", "default-src 'none'; sandbox"))
                .andExpect(header().doesNotExist("X-Interno"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"bytes=0-1,4-5", "items=0-1", ""})
    void unRangoQueNoEsSimpleNoSeReenvia(String rango) throws Exception {
        when(clienteInteracciones.contenidoMultimedia(eq(1L), eq(6L), anyString(), isNull()))
                .thenReturn(ResponseEntity.ok(new byte[] {9}));
        mvc.perform(get("/detalle/1/multimedia/6").header("Range", rango).with(sesion(Datos.VALE)))
                .andExpect(status().isOk()).andExpect(content().bytes(new byte[] {9}));
    }

    @Test
    void eliminaElArchivoPropioYAvisaSiEsAjeno() throws Exception {
        mvc.perform(post("/detalle/1/multimedia/5/eliminar").with(csrf()).with(sesion(Datos.VALE)))
                .andExpect(flash().attribute("avisoMultimedia", "El archivo se eliminó."));
        doThrow(Datos.rechazo(HttpStatus.FORBIDDEN, "Solo el autor puede eliminarlo")).when(clienteInteracciones)
                .eliminarMultimedia(1L, 9L, "token-vale");
        mvc.perform(post("/detalle/1/multimedia/9/eliminar").with(csrf()).with(sesion(Datos.VALE)))
                .andExpect(alerta("Solo el autor puede eliminarlo"));
    }

    private ResultActions subir(MockMultipartFile archivo, String descripcion) throws Exception {
        return mvc.perform(multipart("/detalle/1/multimedia").file(archivo).param("descripcion", descripcion)
                .with(csrf()).with(sesion(Datos.VALE)));
    }

    private void fallarSubida(Exception ex) throws Exception {
        doThrow(ex).when(clienteInteracciones).subirMultimedia(any(), any(), any(), any());
    }

    private static org.springframework.test.web.servlet.ResultMatcher alerta(String mensaje) {
        return flash().attribute("alertaMultimedia", mensaje);
    }
}
