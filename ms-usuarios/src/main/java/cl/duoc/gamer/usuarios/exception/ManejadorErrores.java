package cl.duoc.gamer.usuarios.exception;

import cl.duoc.gamer.usuarios.dto.ErrorResponse;
import cl.duoc.gamer.usuarios.service.IntentosLoginService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.InvalidParameterException;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class ManejadorErrores extends ResponseEntityExceptionHandler {

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<Object> credenciales(CredencialesInvalidasException ex, HttpServletRequest request) {
        return responder(HttpStatus.UNAUTHORIZED, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(RenovacionInvalidaException.class)
    public ResponseEntity<Object> renovacion(RenovacionInvalidaException ex, HttpServletRequest request) {
        return responder(HttpStatus.UNAUTHORIZED, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(CuentaBloqueadaException.class)
    public ResponseEntity<Object> bloqueada(CuentaBloqueadaException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(IntentosLoginService.BLOQUEO.toSeconds()))
                .body(ErrorResponse.de(HttpStatus.TOO_MANY_REQUESTS, ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Object> noEncontrado(RecursoNoEncontradoException ex, HttpServletRequest request) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(DatoEnUsoException.class)
    public ResponseEntity<Object> enUso(DatoEnUsoException ex, HttpServletRequest request) {
        return responder(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI());
    }

    // Dos registros simultaneos con el mismo dato: la base de datos acepta solo el primero
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> duplicado(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Dato duplicado en {}", request.getRequestURI());
        return responder(HttpStatus.CONFLICT, "Alguno de los datos ya está en uso", request.getRequestURI());
    }

    // Parametros mal codificados, por ejemplo "?=x"
    @ExceptionHandler(InvalidParameterException.class)
    public ResponseEntity<Object> malCodificada(InvalidParameterException ex, HttpServletRequest request) {
        return responder(HttpStatus.BAD_REQUEST, "La solicitud no es válida", request.getRequestURI());
    }

    // Otra peticion cambio o elimino el mismo registro mientras se guardaba
    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<Object> simultanea(ConcurrencyFailureException ex, HttpServletRequest request) {
        return responder(HttpStatus.CONFLICT, "Los datos cambiaron mientras los guardabas. Intenta de nuevo",
                request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> inesperado(Exception ex, HttpServletRequest request) {
        log.error("Error no controlado en {}", request.getRequestURI(), ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error interno", request.getRequestURI());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> detalles = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            detalles.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ErrorResponse cuerpo = ErrorResponse.de(status, "Los datos enviados no son válidos", ruta(request), detalles);
        return ResponseEntity.status(status).headers(headers).body(cuerpo);
    }

    // Mismo formato JSON para los errores propios de Spring (404, 405, JSON mal formado, etc.)
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ErrorResponse cuerpo = ErrorResponse.de(status, mensajePara(status), ruta(request));
        return ResponseEntity.status(status).headers(headers).body(cuerpo);
    }

    private String mensajePara(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> "La solicitud no es válida";
            case 404 -> "El recurso solicitado no existe";
            case 405 -> "El método HTTP no está permitido en esta ruta";
            case 415 -> "El tipo de contenido no es compatible, usa application/json";
            default -> "No se pudo procesar la solicitud";
        };
    }

    private ResponseEntity<Object> responder(HttpStatus estado, String mensaje, String ruta) {
        return ResponseEntity.status(estado).body(ErrorResponse.de(estado, mensaje, ruta));
    }

    private String ruta(WebRequest request) {
        return ((ServletWebRequest) request).getRequest().getRequestURI();
    }
}
