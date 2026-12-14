package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BannerTest {

    @Test
    void seLeeDesdeLaRespuestaDeLaApi() {
        Banner banner = Json.leer("{\"id\":1,\"marca\":\"Logi\",\"titulo\":\"Oferta\",\"mensaje\":\"Hoy\","
                + "\"imagen\":\"/img/banners/banner-1.svg\"}", Banner.class);
        assertThat(banner).isEqualTo(new Banner(1L, "Logi", "Oferta", "Hoy", "/img/banners/banner-1.svg"));
    }
}
