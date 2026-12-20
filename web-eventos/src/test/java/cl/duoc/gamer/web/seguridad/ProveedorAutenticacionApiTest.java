package cl.duoc.gamer.web.seguridad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cl.duoc.gamer.web.cliente.ClienteUsuarios;
import cl.duoc.gamer.web.cliente.dto.LoginRespuesta;
import cl.duoc.gamer.web.cliente.dto.UsuarioDatos;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.client.ResourceAccessException;

class ProveedorAutenticacionApiTest {

    private final ClienteUsuarios clienteUsuarios = mock(ClienteUsuarios.class);
    private final ProveedorAutenticacionApi proveedor = new ProveedorAutenticacionApi(clienteUsuarios);
    private final Authentication intento = UsernamePasswordAuthenticationToken.unauthenticated("vale", "clave");

    // Sesgo: con el mismo rol, el nombre de la persona no cambia el resultado del login
    @ParameterizedTest(name = "{1}")
    @CsvSource({"vale,Valentina Mora", "jose,José Muñoz", "camila,Camila Rojas", "sebastian,Sebastián González", "francisca,Francisca Núñez"})
    void elNombreDeLaPersonaNoCambiaSusPermisos(String usuario, String nombre) {
        when(clienteUsuarios.login(usuario, "clave")).thenReturn(Optional.of(respuesta(usuario, nombre, "USUARIO")));
        Authentication resultado = proveedor.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(usuario, "clave"));
        assertThat(resultado.isAuthenticated()).isTrue();
        assertThat(resultado.getAuthorities()).extracting("authority").containsExactly("ROLE_USUARIO");
        assertThat(resultado.getPrincipal()).isInstanceOfSatisfying(UsuarioSesion.class, sesion -> {
            assertThat(sesion.nombreUsuario()).isEqualTo(usuario);
            assertThat(sesion.nombre()).isEqualTo(nombre);
            assertThat(sesion.token()).isEqualTo("jwt");
            assertThat(sesion.tokenRenovacion()).isEqualTo("renovacion");
            assertThat(sesion.debeRenovar()).isFalse();
        });
    }

    @Test
    void laClaveNoQuedaGuardadaDespuesDelLogin() {
        when(clienteUsuarios.login("vale", "clave")).thenReturn(Optional.of(respuesta("vale", "Valentina Mora", "ADMIN")));
        Authentication resultado = proveedor.authenticate(intento);
        assertThat(resultado.getCredentials()).isNull();
        assertThat(resultado.getAuthorities()).extracting("authority").containsExactly("ROLE_ADMIN");
    }

    @Test
    void rechazaCredencialesIncorrectas() {
        when(clienteUsuarios.login(anyString(), anyString())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> proveedor.authenticate(intento)).isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void informaLaCuentaBloqueada() {
        when(clienteUsuarios.login(anyString(), anyString())).thenThrow(new ClienteUsuarios.CuentaBloqueadaException());
        assertThatThrownBy(() -> proveedor.authenticate(intento)).isInstanceOf(LockedException.class);
    }

    @Test
    void informaQueElServicioNoEstaDisponible() {
        when(clienteUsuarios.login(anyString(), anyString())).thenThrow(new ResourceAccessException("sin conexion"));
        assertThatThrownBy(() -> proveedor.authenticate(intento)).isInstanceOf(AuthenticationServiceException.class);
    }

    @Test
    void soloAtiendeLoginsConUsuarioYClave() {
        assertThat(proveedor.supports(UsernamePasswordAuthenticationToken.class)).isTrue();
        assertThat(proveedor.supports(TestingAuthenticationToken.class)).isFalse();
    }

    private LoginRespuesta respuesta(String usuario, String nombre, String rol) {
        return new LoginRespuesta("jwt", "Bearer", 900, "renovacion", new UsuarioDatos(2L, usuario, nombre, "a@b.cl", rol));
    }
}
