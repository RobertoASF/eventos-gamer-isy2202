package cl.duoc.gamer.eventos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.gamer.eventos.dto.MultimediaInfo;
import cl.duoc.gamer.eventos.dto.MultimediaResponse;
import cl.duoc.gamer.eventos.exception.AccionNoPermitidaException;
import cl.duoc.gamer.eventos.exception.RecursoNoEncontradoException;
import cl.duoc.gamer.eventos.exception.SolicitudInvalidaException;
import cl.duoc.gamer.eventos.model.TipoMultimedia;
import cl.duoc.gamer.eventos.repository.EventoRepository;
import cl.duoc.gamer.eventos.repository.MultimediaRepository;
import cl.duoc.gamer.eventos.soporte.Datos;
import java.io.IOException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

class MultimediaServiceTest {

    private final MultimediaRepository repositorio = mock(MultimediaRepository.class);
    private final MultimediaService servicio = new MultimediaService(repositorio, mock(EventoRepository.class),
            mock(EventoService.class), new ValidadorMultimedia());

    @Test
    void guardaElArchivoANombreDelUsuarioDelToken() {
        when(repositorio.save(any())).thenAnswer(llamada -> llamada.getArgument(0));
        when(repositorio.countByEventoIdAndUsuarioId(1L, 2L)).thenReturn((long) MultimediaService.MAXIMO_POR_USUARIO - 1);
        MultimediaResponse respuesta = servicio.agregar(1L, Datos.VALE,
                new MockMultipartFile("archivo", Datos.png()), "Final\ndel torneo");
        assertThat(respuesta.autor()).isEqualTo("Valentina Mora");
        assertThat(respuesta.tipo()).isEqualTo(TipoMultimedia.FOTO);
        assertThat(respuesta.descripcion()).isEqualTo("Final del torneo");
        assertThat(respuesta.puedeEliminar()).isTrue();
    }

    @Test
    void alLlegarAlMaximoNoAceptaMasArchivos() {
        when(repositorio.countByEventoIdAndUsuarioId(1L, 2L)).thenReturn((long) MultimediaService.MAXIMO_POR_USUARIO);
        MultipartFile archivo = new MockMultipartFile("archivo", Datos.png());
        assertThatThrownBy(() -> servicio.agregar(1L, Datos.VALE, archivo, "")).isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("hasta 10");
        verify(repositorio, never()).save(any());
    }

    @Test
    void rechazaUnArchivoAusenteVacioOIlegible() throws Exception {
        MultipartFile ilegible = mock(MultipartFile.class);
        when(ilegible.getBytes()).thenThrow(new IOException("disco"));
        MultipartFile vacio = new MockMultipartFile("archivo", new byte[0]);
        assertThatThrownBy(() -> servicio.agregar(1L, Datos.VALE, null, "")).hasMessageContaining("adjuntar");
        assertThatThrownBy(() -> servicio.agregar(1L, Datos.VALE, vacio, "")).hasMessageContaining("adjuntar");
        assertThatThrownBy(() -> servicio.agregar(1L, Datos.VALE, ilegible, "")).hasMessageContaining("No se pudo leer");
    }

    @Test
    void nadieEliminaElArchivoDeOtraPersona() {
        when(repositorio.buscarInfo(1L, 5L)).thenReturn(Optional.of(new MultimediaInfo(5L, Datos.MATI.id(), "Matías Fuentes",
                TipoMultimedia.FOTO, "image/png", 10, "", Datos.AHORA)));
        assertThatThrownBy(() -> servicio.eliminar(1L, 5L, Datos.VALE)).isInstanceOf(AccionNoPermitidaException.class);
        verify(repositorio, never()).eliminar(any());
        servicio.eliminar(1L, 5L, Datos.MATI);
        verify(repositorio).eliminar(5L);
    }

    @Test
    void informaCuandoElArchivoNoExiste() {
        assertThatThrownBy(() -> servicio.contenido(1L, 9L)).isInstanceOf(RecursoNoEncontradoException.class);
        assertThatThrownBy(() -> servicio.eliminar(1L, 9L, Datos.VALE)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
