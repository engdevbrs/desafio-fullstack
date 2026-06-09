package cl.previred.users.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = {RutValidator.class})
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidRut {
    String message() default "El dígito verificador no corresponde al RUT ingresado";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
