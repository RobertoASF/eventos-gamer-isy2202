package cl.duoc.gamer.eventos.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TipoMultimediaTest {

    @Test
    void losTiposCabenEnLaColumna() {
        assertThat(TipoMultimedia.values()).containsExactly(TipoMultimedia.FOTO, TipoMultimedia.VIDEO)
                .allSatisfy(tipo -> assertThat(tipo.name().length()).isLessThanOrEqualTo(5));
    }
}
