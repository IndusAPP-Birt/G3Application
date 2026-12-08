package eus.birtlh.g3.user.exception;

/**
 * Indica que no se ha encontrado un usuario necesario para la operación.
 */
public class UserNotFoundException extends RuntimeException {

    /**
     * Crea la excepción con el detalle del usuario no encontrado.
     *
     * @param message detalle del error
     */
    public UserNotFoundException(String message) {
        super(message);
    }
}
