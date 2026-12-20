package cl.duoc.gamer.web.seguridad;

import cl.duoc.gamer.web.cliente.ClienteUsuarios;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.web.client.RestClientException;

// Al salir tambien se anula el token de renovacion en ms-usuarios
@Slf4j
@RequiredArgsConstructor
public class CierreSesionApi implements LogoutHandler {

    private final ClienteUsuarios clienteUsuarios;

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication autenticacion) {
        if (autenticacion != null && autenticacion.getPrincipal() instanceof UsuarioSesion usuario) {
            try {
                clienteUsuarios.salir(usuario.tokenRenovacion());
            } catch (RestClientException ex) {
                log.warn("No se pudo anular el token de renovacion del usuario {}", usuario.nombreUsuario());
            }
        }
    }
}
