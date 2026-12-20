package cl.duoc.gamer.web.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

// Cambia el token de acceso por uno nuevo cuando esta por vencer, sin que el usuario lo note
@RequiredArgsConstructor
public class RenovacionTokenFilter extends OncePerRequestFilter {

    private final RenovadorTokens renovador;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain cadena)
            throws ServletException, IOException {
        HttpSession sesion = request.getSession(false);
        if (RenovadorTokens.debeRenovar(SecurityContextHolder.getContext()) && (sesion == null || !renovador.renovar(sesion, false))) {
            SecurityContextHolder.clearContext();
            response.sendRedirect(request.getContextPath() + "/login?expirada");
            return;
        }
        cadena.doFilter(request, response);
    }
}
