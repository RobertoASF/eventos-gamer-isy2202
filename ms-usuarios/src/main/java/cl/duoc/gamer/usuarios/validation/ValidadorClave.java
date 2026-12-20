package cl.duoc.gamer.usuarios.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.nio.charset.StandardCharsets;

public class ValidadorClave implements ConstraintValidator<ClaveSegura, String> {

    private static final int MINIMO = 10;
    // BCrypt solo considera los primeros 72 bytes
    private static final int MAXIMO_BYTES = 72;

    @Override
    public boolean isValid(String clave, ConstraintValidatorContext contexto) {
        return clave != null && clave.length() >= MINIMO
                && clave.getBytes(StandardCharsets.UTF_8).length <= MAXIMO_BYTES
                && clave.chars().anyMatch(Character::isUpperCase)
                && clave.chars().anyMatch(Character::isLowerCase)
                && clave.chars().anyMatch(Character::isDigit);
    }
}
