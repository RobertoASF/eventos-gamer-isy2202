package cl.duoc.gamer.web.seguridad;

import cl.duoc.gamer.web.cliente.dto.LoginRespuesta;
import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.core.AuthenticatedPrincipal;

// Datos del usuario que quedan guardados en su sesion, incluidos los tokens para llamar a las API privadas.
// Los tokens nunca llegan al navegador: solo viaja la cookie de sesion.
// Cada sesion tiene el suyo, asi un usuario nunca usa el token de otro.
public record UsuarioSesion(String nombreUsuario, String nombre, String rol, String token,
        String tokenRenovacion, Instant vence)
        implements AuthenticatedPrincipal, Serializable {

    // Se renueva un poco antes de vencer para que una peticion en curso no se quede con un token vencido
    private static final Duration MARGEN = Duration.ofMinutes(1);

    public static UsuarioSesion desde(LoginRespuesta respuesta) {
        return new UsuarioSesion(respuesta.usuario().nombreUsuario(), respuesta.usuario().nombre(),
                respuesta.usuario().rol(), respuesta.token(), respuesta.tokenRenovacion(),
                Instant.now().plusSeconds(respuesta.expiraEnSegundos()));
    }

    public boolean debeRenovar() {
        return Instant.now().plus(MARGEN).isAfter(vence);
    }

    @Override
    public String getName() {
        return nombreUsuario;
    }

    // No incluye los tokens para que no termine escrito en un log
    @Override
    public String toString() {
        return "UsuarioSesion[nombreUsuario=" + nombreUsuario + ", rol=" + rol + "]";
    }
}
