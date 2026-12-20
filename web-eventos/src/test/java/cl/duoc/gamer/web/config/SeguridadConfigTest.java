package cl.duoc.gamer.web.config;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.web.cliente.ClienteUsuarios;
import cl.duoc.gamer.web.cliente.dto.LoginRespuesta;
import cl.duoc.gamer.web.cliente.dto.Pagina;
import cl.duoc.gamer.web.cliente.dto.UsuarioDatos;
import cl.duoc.gamer.web.soporte.Datos;
import cl.duoc.gamer.web.soporte.PruebaWeb;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentMatchers;
import org.springframework.web.client.ResourceAccessException;

class SeguridadConfigTest extends PruebaWeb {

    @ParameterizedTest
    @ValueSource(strings = {"/", "/inicio", "/buscar", "/login", "/registro", "/css/estilos.css", "/css/tokens.css",
        "/fuentes/dm-sans.woff2", "/js/sitio.js", "/js/detalle.js", "/favicon.svg"})
    void lasPaginasPublicasAbrenSinSesion(String ruta) throws Exception {
        when(clienteEventos.filtros()).thenReturn(Datos.filtros());
        when(clienteEventos.buscar(ArgumentMatchers.any(), ArgumentMatchers.anyInt()))
                .thenReturn(new Pagina<>(List.of(), 0, 9, 0, 0));
        mvc.perform(get(ruta)).andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/detalle/1", "/comunidad", "/perfil", "/publicar", "/mis-eventos", "/empresa", "/detalle/1/multimedia/2", "/ruta-que-no-existe"})
    void lasPaginasPrivadasSinSesionLlevanAlLogin(String ruta) throws Exception {
        mvc.perform(get(ruta)).andExpect(status().is3xxRedirection()).andExpect(header().string("Location", endsWith("/login")));
        verifyNoInteractions(clienteEventos, clienteInteracciones);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/detalle/1/opiniones", "/detalle/1/compartir", "/detalle/1/compartir/X",
        "/detalle/1/opiniones/2/eliminar", "/detalle/1/multimedia/2/eliminar"})
    void losFormulariosExigenElTokenCsrf(String ruta) throws Exception {
        mvc.perform(post(ruta).with(sesion(Datos.VALE))).andExpect(status().isForbidden());
        verifyNoInteractions(clienteInteracciones);
    }

    @Test
    void elLoginCorrectoAbreLaSesion() throws Exception {
        when(clienteUsuarios.login("vale", "clave")).thenReturn(Optional.of(new LoginRespuesta("jwt", "Bearer", 900, "renovacion",
                new UsuarioDatos(2L, "vale", "Valentina Mora", "vale@eventosgamer.cl", "USUARIO"))));
        mvc.perform(post("/login").with(csrf()).param("username", "vale").param("password", "clave"))
                .andExpect(redirectedUrl("/")).andExpect(authenticated().withUsername("vale").withRoles("USUARIO"));
    }

    @Test
    void cadaRechazoDelLoginMuestraSuMensaje() throws Exception {
        when(clienteUsuarios.login("mala", "x")).thenReturn(Optional.empty());
        when(clienteUsuarios.login("bloqueada", "x")).thenThrow(new ClienteUsuarios.CuentaBloqueadaException());
        when(clienteUsuarios.login("caida", "x")).thenThrow(new ResourceAccessException("sin conexion"));
        intentar("mala", "/login?error");
        intentar("bloqueada", "/login?bloqueado");
        intentar("caida", "/login?servicio");
    }

    @Test
    void cerrarSesionEliminaLaCookie() throws Exception {
        mvc.perform(post("/logout").with(csrf()).with(sesion(Datos.VALE)))
                .andExpect(redirectedUrl("/login?salir"))
                .andExpect(header().string("Set-Cookie", containsString("JSESSIONID=;")))
                .andExpect(unauthenticated());
    }

    @Test
    void lasPaginasLlevanLasCabecerasDeSeguridad() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(header().string("Content-Security-Policy", containsString("script-src 'self'")))
                .andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")))
                .andExpect(header().string("Content-Security-Policy", not(containsString("unsafe-inline"))))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(header().string("Permissions-Policy", containsString("geolocation=()")))
                .andExpect(header().string("Cross-Origin-Opener-Policy", "same-origin"))
                .andExpect(content().string(containsString("_csrf")));
    }

    private void intentar(String usuario, String destino) throws Exception {
        mvc.perform(post("/login").with(csrf()).param("username", usuario).param("password", "x"))
                .andExpect(redirectedUrl(destino)).andExpect(unauthenticated());
    }
}
