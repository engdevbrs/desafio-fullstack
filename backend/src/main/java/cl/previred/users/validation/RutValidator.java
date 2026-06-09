package cl.previred.users.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RutValidator implements ConstraintValidator<ValidRut, RutValidatable> {

    @Override
    public boolean isValid(RutValidatable request, ConstraintValidatorContext context) {
        if (request.getRut() == null || request.getDv() == null) {
            return true;
        }
        return computeDv(request.getRut()).equalsIgnoreCase(request.getDv());
    }

    private String computeDv(long rut) {
        int sum = 0;
        int factor = 2;
        long number = rut;

        while (number > 0) {
            sum += (number % 10) * factor;
            number /= 10;
            factor = factor == 7 ? 2 : factor + 1;
        }

        int remainder = 11 - (sum % 11);

        return switch (remainder) {
            case 11 -> "0";
            case 10 -> "K";
            default -> String.valueOf(remainder);
        };
    }
}
