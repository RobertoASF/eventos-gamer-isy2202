package cl.duoc.gamer.eventos.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;

// Aplica las mismas reglas de validacion que usa la API y entrega los campos rechazados
final class Validacion {

    private static final Validator VALIDADOR = Validation.buildDefaultValidatorFactory().getValidator();

    private Validacion() {
    }

    static List<String> camposConError(Object datos) {
        return VALIDADOR.validate(datos).stream().map(ConstraintViolation::getPropertyPath).map(Object::toString)
                .distinct().sorted().toList();
    }
}
