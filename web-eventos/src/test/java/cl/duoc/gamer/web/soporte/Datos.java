package cl.duoc.gamer.web.soporte;

import cl.duoc.gamer.web.cliente.dto.Comentario;
import cl.duoc.gamer.web.cliente.dto.Compartido;
import cl.duoc.gamer.web.cliente.dto.ErrorApi;
import cl.duoc.gamer.web.cliente.dto.EventoDetalle;
import cl.duoc.gamer.web.cliente.dto.EventoResumen;
import cl.duoc.gamer.web.cliente.dto.Expositor;
import cl.duoc.gamer.web.cliente.dto.Filtros;
import cl.duoc.gamer.web.cliente.dto.Foto;
import cl.duoc.gamer.web.cliente.dto.Multimedia;
import cl.duoc.gamer.web.cliente.dto.Opcion;
import cl.duoc.gamer.web.seguridad.UsuarioSesion;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

// Datos de ejemplo que comparten las pruebas del sitio
public final class Datos {

    public static final LocalDateTime FECHA = LocalDateTime.of(2027, 1, 15, 19, 30);
    public static final UsuarioSesion VALE = new UsuarioSesion("vale", "Valentina Mora", "USUARIO", "token-vale",
            "renovacion-vale", java.time.Instant.parse("2099-01-01T00:00:00Z"));

    public static final UsuarioSesion MARCA = new UsuarioSesion("marca", "HyperByte", "EMPRESA", "token-marca",
            "renovacion-marca", java.time.Instant.parse("2099-01-01T00:00:00Z"));

    private Datos() {
    }

    public static EventoResumen resumen(Long id, String nombre) {
        return new EventoResumen(id, nombre, "Torneo abierto", "Valorant", "Torneo", "PRESENCIAL", "Chile",
                "Concepción", FECHA, 5000, 120, "/img/eventos/evento-01.svg");
    }

    public static EventoDetalle detalle(String nombre, String modalidad, String enlace) {
        return new EventoDetalle(1L, nombre, "Descripción del torneo", "Valorant", "Shooter", "Torneo", modalidad,
                "Chile", "Concepción", "Gimnasio Municipal", enlace, FECHA, "Liga Biobío", "Traer mouse", "En línea",
                5000, 64, 120, "/img/eventos/evento-01.svg",
                List.of(new Foto("/img/eventos/evento-01-1.svg", "Escenario")), true, false, true, false,
                List.of(new Expositor("Daniela Fuentes", "Estrategia")), List.of("HyperByte"), false);
    }

    public static Comentario comentario(String autor, String texto, boolean propio) {
        return new Comentario(7L, autor, 4, texto, FECHA, true, propio, propio);
    }

    public static Multimedia multimedia(Long id, String tipo) {
        return new Multimedia(id, "Matías Fuentes", tipo, "VIDEO".equals(tipo) ? "video/webm" : "image/png", 2048,
                "Final del torneo", FECHA, true);
    }

    public static Compartido compartido(String autor, String mensaje) {
        return new Compartido(3L, autor, "SITIO", mensaje, FECHA, resumen(1L, "Copa Ñuble"));
    }

    public static Filtros filtros() {
        return new Filtros(List.of(new Opcion(1L, "Valorant")), List.of(new Opcion(2L, "Torneo")),
                List.of("Chile"), List.of("Concepción"), List.of("PRESENCIAL", "ONLINE"));
    }

    // Rechazo de la API con su cuerpo de error ya interpretado
    public static HttpClientErrorException rechazo(HttpStatus estado, String mensaje) {
        return rechazo(estado, mensaje, null);
    }

    public static HttpClientErrorException rechazo(HttpStatus estado, String mensaje, Map<String, String> detalles) {
        HttpClientErrorException ex = HttpClientErrorException.create(estado, estado.getReasonPhrase(),
                new HttpHeaders(), new byte[0], StandardCharsets.UTF_8);
        ex.setBodyConvertFunction(tipo -> mensaje == null && detalles == null ? null : new ErrorApi(estado.value(), mensaje, detalles));
        return ex;
    }
}
