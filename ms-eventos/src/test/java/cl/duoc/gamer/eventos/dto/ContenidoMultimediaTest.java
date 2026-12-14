package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ContenidoMultimediaTest {

    private final ContenidoMultimedia video = new ContenidoMultimedia("video/webm", new byte[] {1, 2});

    @Test
    void comparaElContenidoDelArchivo() {
        assertThat(video).isEqualTo(new ContenidoMultimedia("video/webm", new byte[] {1, 2}))
                .hasSameHashCodeAs(new ContenidoMultimedia("video/webm", new byte[] {1, 2}))
                .isNotEqualTo(new ContenidoMultimedia("video/mp4", new byte[] {1, 2}))
                .isNotEqualTo(new ContenidoMultimedia("video/webm", new byte[] {3}))
                .isNotEqualTo("otro tipo");
    }

    @Test
    void elTextoInformaElTamanoYNoLosBytes() {
        assertThat(video).hasToString("ContenidoMultimedia[tipoContenido=video/webm, bytes=2]");
        assertThat(new ContenidoMultimedia("video/webm", null).toString()).contains("bytes=0");
    }
}
