package cl.duoc.gamer.usuarios.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidadorClave.class)
public @interface ClaveSegura {

    String message() default "La contraseña debe tener entre 10 y 72 caracteres, con mayúscula, minúscula y número";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
