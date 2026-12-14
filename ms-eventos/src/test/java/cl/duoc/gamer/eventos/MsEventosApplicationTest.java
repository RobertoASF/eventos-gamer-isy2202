package cl.duoc.gamer.eventos;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.service.EventoService;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringApplicationRunListener;
import org.springframework.context.ConfigurableApplicationContext;

class MsEventosApplicationTest {

    @Test
    void elServicioArrancaCompleto() {
        AtomicReference<ConfigurableApplicationContext> contexto = new AtomicReference<>();
        SpringApplicationRunListener captura = new SpringApplicationRunListener() {
            @Override
            public void ready(ConfigurableApplicationContext listo, Duration tiempo) {
                contexto.set(listo);
            }
        };
        SpringApplication.withHook(aplicacion -> captura, () -> MsEventosApplication.main(new String[] {
            "--spring.profiles.active=prueba", "--server.port=0", "--management.server.port=0",
            "--spring.datasource.url=jdbc:h2:mem:arranque-eventos;MODE=MySQL"}));
        try (ConfigurableApplicationContext listo = contexto.get()) {
            assertThat(listo.isRunning()).isTrue();
            assertThat(listo.getBean(EventoService.class).recientes(6)).isEmpty();
        }
    }
}
