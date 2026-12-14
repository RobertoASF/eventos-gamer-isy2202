package cl.duoc.gamer.web.cliente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.web.soporte.ServidorApiFalso;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

class FabricaClientesTest {

    @Test
    void elClienteUsaLaDireccionBaseConfigurada() throws Exception {
        try (ServidorApiFalso api = new ServidorApiFalso()) {
            api.responder("GET", "/hola", 200, "\"ok\"");
            RestClient cliente = FabricaClientes.crear(RestClient.builder(), api.url());
            assertThat(cliente.get().uri("/hola").retrieve().body(String.class)).contains("ok");
        }
    }

    @Test
    void siLaApiNoRespondeFallaDentroDelTiempoDefinido() throws Exception {
        // Acepta la conexion pero nunca contesta
        try (ServerSocket mudo = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            RestClient cliente = FabricaClientes.crear(RestClient.builder(),
                    "http://localhost:" + mudo.getLocalPort(), Duration.ofMillis(200));
            long inicio = System.nanoTime();
            assertThatThrownBy(() -> cliente.get().uri("/").retrieve().toBodilessEntity())
                    .isInstanceOf(ResourceAccessException.class);
            assertThat(Duration.ofNanos(System.nanoTime() - inicio)).isLessThan(Duration.ofSeconds(8));
        }
    }
}
