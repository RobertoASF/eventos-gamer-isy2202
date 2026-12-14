package cl.duoc.gamer.web;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.web.config.SeguridadConfig;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringApplicationRunListener;
import org.springframework.context.ConfigurableApplicationContext;

class WebEventosApplicationTest {

    @Test
    void elSitioArrancaConSuConfiguracionDeSeguridad() {
        AtomicReference<ConfigurableApplicationContext> contexto = new AtomicReference<>();
        SpringApplicationRunListener captura = new SpringApplicationRunListener() {
            @Override
            public void ready(ConfigurableApplicationContext listo, Duration tiempo) {
                contexto.set(listo);
            }
        };
        SpringApplication.withHook(aplicacion -> captura,
                () -> WebEventosApplication.main(new String[] {"--server.port=0"}));
        try (ConfigurableApplicationContext listo = contexto.get()) {
            assertThat(listo.isRunning()).isTrue();
            assertThat(listo.getBean(SeguridadConfig.class)).isNotNull();
            assertThat(listo.getEnvironment().getProperty("server.servlet.context-path")).isEqualTo("/eventos");
        }
    }
}
