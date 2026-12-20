package cl.duoc.gamer.web.controller;

import cl.duoc.gamer.web.cliente.MensajesApi;
import cl.duoc.gamer.web.cliente.dto.ErrorApi;
import java.util.Map;
import org.springframework.validation.BindingResult;
import org.springframework.web.client.HttpClientErrorException;

// Pasa los errores de validacion de la API a los campos del formulario
final class ErroresApi {

    private static final int CONFLICTO = 409;
    private static final int INVALIDO = 400;

    private ErroresApi() {
    }

    // Los rechazos que no son de datos (401, 403, 404) siguen hacia ManejadorErroresWeb
    static void copiar(HttpClientErrorException ex, BindingResult errores) {
        int estado = ex.getStatusCode().value();
        if (estado != INVALIDO && estado != CONFLICTO) {
            throw ex;
        }
        for (Map.Entry<String, String> detalle : MensajesApi.detalles(ex).entrySet()) {
            if (errores.getFieldType(detalle.getKey()) == null) {
                errores.reject("api", detalle.getValue());
            } else {
                errores.rejectValue(detalle.getKey(), "api", detalle.getValue());
            }
        }
        if (!errores.hasErrors()) {
            errores.reject("api", MensajesApi.de(ex));
        }
    }
}
