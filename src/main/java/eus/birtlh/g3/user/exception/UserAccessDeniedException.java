package eus.birtlh.g3.user.exception;

/**
 * Indica que el usuario autenticado carece de permiso para realizar la operación solicitada.
 */
public class UserAccessDeniedException extends RuntimeException {

    /**
     * Crea la excepción con el detalle de la autorización denegada.
     *
     * @param message detalle del error
     */
    public UserAccessDeniedException(String message) {
        super(message);
    }
}
