package cl.duoc.gamer.web.modelo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RedSocialTest {

    @Test
    void encuentraLaRedSinDistinguirMayusculas() {
        assertThat(RedSocial.buscar("whatsapp")).contains(RedSocial.WHATSAPP);
        assertThat(RedSocial.WHATSAPP.getNombre()).isEqualTo("WhatsApp");
    }

    @Test
    void rechazaCualquierValorFueraDeLaLista() {
        assertThat(RedSocial.buscar("SITIO")).isEmpty();
        assertThat(RedSocial.buscar(null)).isEmpty();
    }
}
