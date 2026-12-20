package cl.duoc.gamer.eventos.service;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.TipoMultimedia;
import org.junit.jupiter.api.Test;

class ArchivoValidadoTest {

    private final ArchivoValidado foto = new ArchivoValidado(TipoMultimedia.FOTO, "image/png", new byte[] {1, 2});

    @Test
    void dosArchivosConElMismoContenidoSonIguales() {
        ArchivoValidado copia = new ArchivoValidado(TipoMultimedia.FOTO, "image/png", new byte[] {1, 2});
        assertThat(copia).isEqualTo(foto).hasSameHashCodeAs(foto);
    }

    @Test
    void cualquierDiferenciaLosDistingue() {
        assertThat(foto).isNotEqualTo(new ArchivoValidado(TipoMultimedia.VIDEO, "image/png", new byte[] {1, 2}))
                .isNotEqualTo(new ArchivoValidado(TipoMultimedia.FOTO, "image/jpeg", new byte[] {1, 2}))
                .isNotEqualTo(new ArchivoValidado(TipoMultimedia.FOTO, "image/png", new byte[] {9}));
        assertThat(foto.equals((Object) "otro tipo")).isFalse();
    }

    @Test
    void elTextoInformaElTamanoYNoLosBytes() {
        assertThat(foto).hasToString("ArchivoValidado[tipo=FOTO, tipoContenido=image/png, bytes=2]");
        assertThat(new ArchivoValidado(TipoMultimedia.FOTO, "image/png", null).toString()).contains("bytes=0");
    }
}
