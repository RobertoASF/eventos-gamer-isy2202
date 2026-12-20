package cl.duoc.gamer.web.seguridad;

import cl.duoc.gamer.web.cliente.ClienteUsuarios;
import cl.duoc.gamer.web.cliente.dto.LoginRespuesta;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.client.RestClientException;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

// Cambia el token de acceso por uno nuevo cuando esta por vencer, sin que el usuario lo note
@Slf4j
@RequiredArgsConstructor
public class RenovacionTokenFilter extends OncePerRequestFilter {

    private static final String CONTEXTO = HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY;

    private final ClienteUsuarios clienteUsuarios;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain cadena)
            throws ServletException, IOException {
        HttpSession sesion = request.getSession(false);
        if (debeRenovar(SecurityContextHolder.getContext()) && (sesion == null || !renovar(sesion))) {
            SecurityContextHolder.clearContext();
            response.sendRedirect(request.getContextPath() + "/login?expirada");
            return;
        }
        cadena.doFilter(request, response);
    }

    // El token de renovacion sirve una sola vez. Las peticiones simultaneas de una sesion esperan su turno
    // y usan el token que consiguio la primera
    private boolean renovar(HttpSession sesion) {
        synchronized (WebUtils.getSessionMutex(sesion)) {
            try {
                if (!(sesion.getAttribute(CONTEXTO) instanceof SecurityContext guardado)) {
                    return false;
                }
                if (!debeRenovar(guardado)) {
                    SecurityContextHolder.setContext(guardado);
                    return true;
                }
                return pedirTokens(sesion, guardado.getAuthentication());
            } catch (IllegalStateException ex) {
                // Otra peticion cerro la sesion mientras esta esperaba
                return false;
            }
        }
    }

    private boolean pedirTokens(HttpSession sesion, Authentication actual) {
        UsuarioSesion usuario = (UsuarioSesion) actual.getPrincipal();
        Optional<LoginRespuesta> respuesta;
        try {
            respuesta = clienteUsuarios.renovar(usuario.tokenRenovacion());
        } catch (RestClientException ex) {
            // Falla pasajera: se sigue con el token actual y la proxima peticion lo intenta de nuevo
            log.warn("No se pudo renovar el token del usuario {}", usuario.nombreUsuario());
            return true;
        }
        if (respuesta.isEmpty()) {
            log.warn("Renovacion rechazada: se cierra la sesion del usuario {}", usuario.nombreUsuario());
            sesion.invalidate();
            return false;
        }
        UsernamePasswordAuthenticationToken nuevo =
                ProveedorAutenticacionApi.autenticado(UsuarioSesion.desde(respuesta.get()));
        nuevo.setDetails(actual.getDetails());
        SecurityContext contexto = new SecurityContextImpl(nuevo);
        SecurityContextHolder.setContext(contexto);
        sesion.setAttribute(CONTEXTO, contexto);
        return true;
    }

    private static boolean debeRenovar(SecurityContext contexto) {
        Authentication autenticacion = contexto.getAuthentication();
        return autenticacion != null && autenticacion.getPrincipal() instanceof UsuarioSesion usuario
                && usuario.debeRenovar();
    }
}
