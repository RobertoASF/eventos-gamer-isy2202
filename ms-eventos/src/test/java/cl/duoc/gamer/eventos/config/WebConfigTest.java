package cl.duoc.gamer.eventos.config;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.security.UsuarioTokenResolver;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;

class WebConfigTest {

    @Test
    void registraElResolutorDelUsuarioDelToken() {
        UsuarioTokenResolver resolutor = new UsuarioTokenResolver();
        List<HandlerMethodArgumentResolver> registrados = new ArrayList<>();
        new WebConfig(resolutor).addArgumentResolvers(registrados);
        assertThat(registrados).containsExactly(resolutor);
    }
}
