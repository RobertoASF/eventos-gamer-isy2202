package cl.duoc.gamer.eventos.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TextoSeguroTest {

    @Test
    void unaLineaNoConservaSaltosNiCaracteresDeControl() {
        assertThat(TextoSeguro.linea(" Final\r\ndel\u0000torneo ")).isEqualTo("Final  del torneo");
        assertThat(TextoSeguro.linea(null)).isEmpty();
    }

    @Test
    void losParrafosConservanHastaUnaLineaEnBlanco() {
        assertThat(TextoSeguro.parrafos("uno\r\n\r\n\r\n\r\ndos\rtres\u0007")).isEqualTo("uno\n\ndos\ntres");
        assertThat(TextoSeguro.parrafos(null)).isEmpty();
    }

    @Test
    void respetaTildesEmojisYOtrosAlfabetos() {
        assertThat(TextoSeguro.parrafos("¡Ñandú! 🎮 大会 بطولة")).isEqualTo("¡Ñandú! 🎮 大会 بطولة");
    }
}
