package cl.previred.users.exception;

public class DuplicateFieldException extends RuntimeException {

    public DuplicateFieldException() {
        super("Ya existe un usuario creado con estos datos");
    }
}