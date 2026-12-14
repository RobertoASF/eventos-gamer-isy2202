package cl.duoc.gamer.web.modelo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnlacesCompartirTest {

    @Test
    void soloAceptaUnaDireccionPublicaSegura() {
        assertThatThrownBy(() -> new EnlacesCompartir("http://sitio.cl")).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void armaLaDireccionDelEventoConOSinBarraFinal() {
        assertThat(new EnlacesCompartir("https://sitio.cl/eventos/").urlEvento(4L))
                .isEqualTo(new EnlacesCompartir("https://sitio.cl/eventos").urlEvento(4L))
                .isEqualTo("https://sitio.cl/eventos/detalle/4");
    }

    @Test
    void elNombreDelEventoNoPuedeAgregarParametrosAlEnlace() {
        List<EnlacesCompartir.EnlaceRed> enlaces =
                new EnlacesCompartir("https://sitio.cl").enlaces(4L, "Ñandú & Cía&url=https://malo.cl");
        assertThat(enlaces).extracting(EnlacesCompartir.EnlaceRed::red).containsExactlyInAnyOrder(RedSocial.values());
        assertThat(enlaces).allSatisfy(enlace -> {
            URI uri = URI.create(enlace.url());
            // Solo hay una direccion para compartir y siempre es la del sitio
            assertThat(uri.getRawQuery().split("&")).filteredOn(p -> p.startsWith("url=") || p.startsWith("u="))
                    .allSatisfy(p -> assertThat(p).endsWith("https%3A%2F%2Fsitio.cl%2Fdetalle%2F4"));
            assertThat(uri.getScheme()).isEqualTo("https");
            assertThat(uri.getRawQuery()).doesNotContain("https://malo.cl").contains("https%3A%2F%2Fsitio.cl%2Fdetalle%2F4");
        });
    }
}
