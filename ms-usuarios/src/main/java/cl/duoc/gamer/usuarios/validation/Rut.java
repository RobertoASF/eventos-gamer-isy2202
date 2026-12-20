package cl.duoc.gamer.usuarios.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidadorRut.class)
public @interface Rut {

    String message() default "El RUT no es válido. Escríbelo como 76123456-0";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
