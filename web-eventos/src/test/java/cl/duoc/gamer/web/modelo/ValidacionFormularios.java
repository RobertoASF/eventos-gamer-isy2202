package cl.duoc.gamer.web.modelo;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;

// Aplica las mismas reglas de validacion que usa el sitio y entrega los campos rechazados
final class ValidacionFormularios {

    private static final Validator VALIDADOR = Validation.buildDefaultValidatorFactory().getValidator();

    private ValidacionFormularios() {
    }

    static List<String> camposConError(Object formulario) {
        return VALIDADOR.validate(formulario).stream().map(ConstraintViolation::getPropertyPath)
                .map(Object::toString).distinct().sorted().toList();
    }
}
