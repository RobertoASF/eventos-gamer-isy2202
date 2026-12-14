package cl.duoc.gamer.eventos.controller;

import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.model.Multimedia;
import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

class MultimediaControllerTest extends PruebaApi {

    private Evento evento;
    private String ruta;

    @BeforeEach
    void preparar() {
        evento = guardarEvento("Copa Ñuble");
        ruta = "/api/eventos/" + evento.getId() + "/multimedia";
    }

    @Test
    void subeUnaFotoYQuedaEnElListado() throws Exception {
        subir(Datos.png(), "Final").andExpect(status().isCreated()).andExpect(jsonPath("$.tipo").value("FOTO"))
                .andExpect(jsonPath("$.autor").value("Valentina Mora"));
        pedir(GET, ruta, Datos.MATI, null).andExpect(jsonPath("$[0].descripcion").value("Final"))
                .andExpect(jsonPath("$[0].puedeEliminar").value(false));
    }

    @Test
    void rechazaUnArchivoQueSoloDiceSerUnaFoto() throws Exception {
        subir("<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8), "x").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Solo se aceptan fotos JPG o PNG y videos MP4 o WebM"));
    }

    @Test
    void limitaElLargoDeLaDescripcion() throws Exception {
        subir(Datos.png(), "a".repeat(121)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.descripcion").exists());
    }

    @Test
    void entregaElArchivoPorPartesYProtegido() throws Exception {
        Multimedia video = guardar(Datos.multimedia(evento, Datos.VALE, new byte[] {1, 2, 3, 4, 5}));
        mvc.perform(get(ruta + "/" + video.getId() + "/contenido").header("Range", "bytes=1-2")
                .header("Authorization", "Bearer " + token(Datos.MATI)))
                .andExpect(status().isPartialContent()).andExpect(content().bytes(new byte[] {2, 3}))
                .andExpect(header().string("Content-Security-Policy", "default-src 'none'; sandbox"))
                .andExpect(header().string("Cache-Control", "no-store"));
    }

    @Test
    void unArchivoNoSePuedePedirDesdeOtroEvento() throws Exception {
        Multimedia video = guardar(Datos.multimedia(evento, Datos.VALE, new byte[] {1}));
        Long otro = guardarEvento("Otro evento").getId();
        pedir(GET, "/api/eventos/" + otro + "/multimedia/" + video.getId() + "/contenido", Datos.VALE, null)
                .andExpect(status().isNotFound());
    }

    @Test
    void soloElAutorOUnAdministradorPuedeEliminar() throws Exception {
        String propia = ruta + "/" + guardar(Datos.multimedia(evento, Datos.VALE, new byte[] {1})).getId();
        String moderada = ruta + "/" + guardar(Datos.multimedia(evento, Datos.VALE, new byte[] {1})).getId();
        pedir(DELETE, propia, Datos.MATI, null).andExpect(status().isForbidden());
        pedir(DELETE, propia, Datos.VALE, null).andExpect(status().isNoContent());
        pedir(DELETE, moderada, Datos.ADMIN, null).andExpect(status().isNoContent());
    }

    private ResultActions subir(byte[] datos, String descripcion) throws Exception {
        return mvc.perform(multipart(ruta).file(new MockMultipartFile("archivo", "foto.png", "image/png", datos))
                .param("descripcion", descripcion).header("Authorization", "Bearer " + token(Datos.VALE)));
    }
}
