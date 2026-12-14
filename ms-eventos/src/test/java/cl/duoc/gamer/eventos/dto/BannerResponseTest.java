package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.soporte.Datos;
import org.junit.jupiter.api.Test;

class BannerResponseTest {

    @Test
    void copiaLosDatosVisiblesDelAviso() {
        assertThat(BannerResponse.desde(Datos.banner("Logi", 1, true)))
                .isEqualTo(new BannerResponse(null, "Logi", "Oferta de Logi", "Solo esta semana", "/img/banners/banner-1.svg"));
    }
}
