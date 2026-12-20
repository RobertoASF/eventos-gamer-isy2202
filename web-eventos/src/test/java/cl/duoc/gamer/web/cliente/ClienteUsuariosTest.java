package cl.duoc.gamer.web.cliente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.web.modelo.PerfilForm;
import cl.duoc.gamer.web.modelo.RegistroForm;
import cl.duoc.gamer.web.soporte.ServidorApiFalso;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

class ClienteUsuariosTest {

    private static final String CSRF = "{\"cabecera\":\"X-XSRF-TOKEN\",\"token\":\"t-123\"}";

    private ServidorApiFalso api;
    private ClienteUsuarios cliente;

    @BeforeEach
    void preparar() throws Exception {
        api = new ServidorApiFalso();
        cliente = new ClienteUsuarios(RestClient.builder(), api.url());
        csrf(CSRF, "XSRF-TOKEN=t-123; Path=/; HttpOnly; SameSite=Strict");
    }

    @AfterEach
    void cerrar() {
        api.close();
    }

    @Test
    void enviaElTokenCsrfEnLaCookieYEnElEncabezado() {
        api.responder("POST", "/api/auth/login", 200, "{\"token\":\"jwt\",\"tipo\":\"Bearer\",\"expiraEnSegundos\":3600,"
                + "\"usuario\":{\"id\":2,\"nombreUsuario\":\"vale\",\"nombre\":\"Valentina Mora\",\"rol\":\"USUARIO\"}}");
        assertThat(cliente.login("vale", "clave")).get().satisfies(r -> {
            assertThat(r.token()).isEqualTo("jwt");
            assertThat(r.usuario().rol()).isEqualTo("USUARIO");
        });
        assertThat(api.ultima().cabeceras()).containsEntry("x-xsrf-token", "t-123")
                .containsEntry("cookie", "XSRF-TOKEN=t-123");
        assertThat(api.ultima().cuerpo()).contains("\"nombreUsuario\":\"vale\"", "\"password\":\"clave\"");
    }

    @ParameterizedTest
    @ValueSource(ints = {400, 401})
    void unRechazoDeCredencialesEntregaVacio(int estado) {
        api.responder("POST", "/api/auth/login", estado, "{}");
        assertThat(cliente.login("vale", "mala")).isEmpty();
    }

    @Test
    void distingueLaCuentaBloqueada() {
        api.responder("POST", "/api/auth/login", 429, "{}");
        assertThatThrownBy(() -> cliente.login("vale", "mala"))
                .isInstanceOf(ClienteUsuarios.CuentaBloqueadaException.class).hasMessageContaining("bloqueada");
    }

    @Test
    void unaCaidaDelServicioNoSeConfundeConUnaClaveIncorrecta() {
        api.responder("POST", "/api/auth/login", 503, "{}");
        assertThatThrownBy(() -> cliente.login("vale", "clave")).isInstanceOf(HttpServerErrorException.class);
    }

    @Test
    void noIntentaElLoginSinLaCookieCsrf() {
        csrf(CSRF, "OTRA=1");
        assertThatThrownBy(() -> cliente.login("vale", "clave")).isInstanceOf(RestClientException.class)
                .hasMessageContaining("cookie");
        assertThat(api.ultima().metodo()).isEqualTo("GET");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{}", "{\"cabecera\":\"X-XSRF-TOKEN\"}"})
    void noIntentaElLoginSiElTokenCsrfVieneIncompleto(String cuerpo) {
        csrf(cuerpo, "XSRF-TOKEN=t-123");
        assertThatThrownBy(() -> cliente.login("vale", "clave")).isInstanceOf(RestClientException.class);
        assertThat(api.ultima().metodo()).isEqualTo("GET");
    }

    @Test
    void registraUsuariosYEmpresasConElTokenCsrf() {
        RegistroForm datos = new RegistroForm();
        datos.setNombreUsuario("nueva");
        api.responder("POST", "/api/registro/usuarios", 201, "{}").responder("POST", "/api/registro/empresas", 201, "{}");
        cliente.registrar(datos, false);
        assertThat(api.ultima().uri()).isEqualTo("/api/registro/usuarios");
        assertThat(api.ultima().cabeceras()).containsEntry("x-xsrf-token", "t-123");
        cliente.registrar(datos, true);
        assertThat(api.ultima().uri()).isEqualTo("/api/registro/empresas");
        assertThat(api.ultima().cuerpo()).contains("\"nombreUsuario\":\"nueva\"");
    }

    @Test
    void leeYGuardaElPerfilConElTokenDelUsuario() {
        api.responder("GET", "/api/usuarios/perfil", 200, "{\"id\":2,\"nombreUsuario\":\"vale\",\"avatar\":\"avatar-3\","
                + "\"juegos\":[1,4],\"notificarEventos\":true,\"notificarComunidad\":false}")
                .responder("PUT", "/api/usuarios/perfil", 200, "{}");
        PerfilForm datos = PerfilForm.desde(cliente.perfil("abc"));
        assertThat(datos.getJuegos()).containsExactly(1L, 4L);
        cliente.actualizarPerfil("abc", datos);
        assertThat(api.ultima().metodo()).isEqualTo("PUT");
        assertThat(api.ultima().cabeceras()).containsEntry("authorization", "Bearer abc");
        assertThat(api.ultima().cuerpo()).contains("\"avatar\":\"avatar-3\"");
    }

    @Test
    void renuevaYCierraLaSesionConElTokenDeRenovacion() {
        api.responder("POST", "/api/auth/renovar", 200, "{\"token\":\"jwt-2\",\"expiraEnSegundos\":900,"
                + "\"tokenRenovacion\":\"r-2\"}");
        assertThat(cliente.renovar("r-1")).get().satisfies(r -> {
            assertThat(r.token()).isEqualTo("jwt-2");
            assertThat(r.tokenRenovacion()).isEqualTo("r-2");
        });
        assertThat(api.ultima().cuerpo()).isEqualTo("{\"tokenRenovacion\":\"r-1\"}");
        api.responder("POST", "/api/auth/salir", 204, "");
        cliente.salir("r-2");
        assertThat(api.ultima().cuerpo()).isEqualTo("{\"tokenRenovacion\":\"r-2\"}");
        assertThat(api.ultima().cabeceras()).containsEntry("x-xsrf-token", "t-123");
    }

    @ParameterizedTest
    @ValueSource(ints = {400, 401})
    void unaRenovacionRechazadaEntregaVacio(int estado) {
        api.responder("POST", "/api/auth/renovar", estado, "{}");
        assertThat(cliente.renovar("r-1")).isEmpty();
    }

    private void csrf(String cuerpo, String cookie) {
        api.responder("GET", "/api/auth/csrf", 200, "application/json", cuerpo.getBytes(StandardCharsets.UTF_8),
                Map.of("Set-Cookie", cookie));
    }
}
