package cl.duoc.gamer.usuarios.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Locale;

// Comprueba el digito verificador con el algoritmo de modulo 11
public class ValidadorRut implements ConstraintValidator<Rut, String> {

    @Override
    public boolean isValid(String rut, ConstraintValidatorContext contexto) {
        if (rut == null) {
            return false;
        }
        String limpio = normalizar(rut);
        if (!limpio.matches("[0-9]{7,8}-[0-9K]")) {
            return false;
        }
        int suma = 0;
        int factor = 2;
        for (int i = limpio.length() - 3; i >= 0; i--) {
            suma += (limpio.charAt(i) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - suma % 11;
        String esperado = switch (resto) {
            case 11 -> "0";
            case 10 -> "K";
            default -> String.valueOf(resto);
        };
        return limpio.endsWith("-" + esperado);
    }

    public static String normalizar(String rut) {
        return rut.trim().replace(".", "").toUpperCase(Locale.ROOT);
    }
}
