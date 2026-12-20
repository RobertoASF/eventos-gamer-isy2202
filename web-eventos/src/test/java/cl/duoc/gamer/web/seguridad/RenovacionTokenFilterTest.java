package cl.duoc.gamer.web.seguridad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.gamer.web.cliente.ClienteUsuarios;
import cl.duoc.gamer.web.cliente.dto.LoginRespuesta;
import cl.duoc.gamer.web.cliente.dto.UsuarioDatos;
import cl.duoc.gamer.web.soporte.Datos;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.client.ResourceAccessException;

class RenovacionTokenFilterTest {

    private static final String CONTEXTO = HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY;
    private static final UsuarioSesion POR_VENCER =
            new UsuarioSesion("vale", "Valentina Mora", "USUARIO", "jwt-1", "r-1", Instant.now());

    private final ClienteUsuarios cliente = mock(ClienteUsuarios.class);
    private final RenovacionTokenFilter filtro = new RenovacionTokenFilter(new RenovadorTokens(cliente));
    private final MockHttpSession sesion = new MockHttpSession();

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void unTokenVigenteNoSeRenueva() throws Exception {
        assertThat(pasar(Datos.VALE)).isEqualTo("token-vale");
        verify(cliente, never()).renovar(anyString());
    }

    @Test
    void sinSesionLaPeticionSigue() throws Exception {
        MockFilterChain cadena = new MockFilterChain();
        filtro.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), cadena);
        assertThat(cadena.getRequest()).isNotNull();
    }

    @Test
    void unTokenPorVencerSeCambiaEnLaSesion() throws Exception {
        when(cliente.renovar("r-1")).thenReturn(Optional.of(respuesta()));
        assertThat(pasar(POR_VENCER)).isEqualTo("jwt-2");
        assertThat(((UsuarioSesion) ((SecurityContext) sesion.getAttribute(CONTEXTO)).getAuthentication()
                .getPrincipal()).tokenRenovacion()).isEqualTo("r-2");
    }

    // Regresion: si dos peticiones usaran el mismo token, ms-usuarios lo tomaria como un robo
    @Test
    void lasPeticionesSimultaneasRenuevanUnaSolaVez() throws Exception {
        when(cliente.renovar("r-1")).thenAnswer(llamada -> {
            Thread.sleep(100);
            return Optional.of(respuesta());
        });
        sesion.setAttribute(CONTEXTO, contexto(POR_VENCER));
        List<Callable<String>> peticiones = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            peticiones.add(this::pasarConContextoAnterior);
        }
        ExecutorService hilos = Executors.newFixedThreadPool(4);
        try {
            for (Future<String> resultado : hilos.invokeAll(peticiones)) {
                assertThat(resultado.get()).isEqualTo("jwt-2");
            }
        } finally {
            hilos.shutdownNow();
        }
        verify(cliente, times(1)).renovar("r-1");
    }

    @Test
    void unaRenovacionRechazadaCierraLaSesion() throws Exception {
        when(cliente.renovar("r-1")).thenReturn(Optional.empty());
        sesion.setAttribute(CONTEXTO, contexto(POR_VENCER));
        assertThat(pasarConContextoAnterior()).isEqualTo("/eventos/login?expirada");
        assertThat(sesion.isInvalid()).isTrue();
        // Otra peticion que esperaba su turno encuentra la sesion cerrada
        assertThat(pasarConContextoAnterior()).isEqualTo("/eventos/login?expirada");
    }

    @Test
    void unaSesionSinContextoGuardadoPideIniciarSesion() throws Exception {
        assertThat(pasarConContextoAnterior()).isEqualTo("/eventos/login?expirada");
    }

    @Test
    void unaFallaPasajeraNoCierraLaSesion() throws Exception {
        when(cliente.renovar("r-1")).thenThrow(new ResourceAccessException("sin conexion"));
        assertThat(pasar(POR_VENCER)).isEqualTo("jwt-1");
        assertThat(sesion.isInvalid()).isFalse();
    }

    @Test
    void salirAnulaElTokenAunqueLaApiFalle() {
        CierreSesionApi cierre = new CierreSesionApi(cliente);
        cierre.logout(null, null, null);
        verify(cliente, never()).salir(anyString());
        doThrow(new ResourceAccessException("sin conexion")).when(cliente).salir("r-1");
        cierre.logout(null, null, contexto(POR_VENCER).getAuthentication());
        verify(cliente).salir("r-1");
    }

    private String pasar(UsuarioSesion usuario) throws Exception {
        sesion.setAttribute(CONTEXTO, contexto(usuario));
        return filtrar(usuario);
    }

    private String pasarConContextoAnterior() throws Exception {
        return filtrar(POR_VENCER);
    }

    // Entrega el token con que siguio la peticion o la direccion a la que se redirigio
    private String filtrar(UsuarioSesion usuario) throws Exception {
        SecurityContextHolder.setContext(contexto(usuario));
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/eventos/comunidad");
        request.setContextPath("/eventos");
        request.setSession(sesion);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filtro.doFilter(request, response, new MockFilterChain());
        if (response.getRedirectedUrl() != null) {
            return response.getRedirectedUrl();
        }
        return ((UsuarioSesion) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).token();
    }

    private static SecurityContext contexto(UsuarioSesion usuario) {
        return new SecurityContextImpl(ProveedorAutenticacionApi.autenticado(usuario));
    }

    private static LoginRespuesta respuesta() {
        return new LoginRespuesta("jwt-2", "Bearer", 900, "r-2",
                new UsuarioDatos(2L, "vale", "Valentina Mora", "a@b.cl", "USUARIO"));
    }
}
