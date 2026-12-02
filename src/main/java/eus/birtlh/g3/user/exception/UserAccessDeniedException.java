package eus.birtlh.g3.user.exception;

/**
 * Indica que el usuario autenticado no puede realizar la operación solicitada sobre usuarios.
 */
public class UserAccessDeniedException extends RuntimeException {

    /**
     * Crea la excepción con el detalle de la autorización denegada.
     *
     * @param message detalle del acceso denegado
     */
    public UserAccessDeniedException(String message) {
        super(message);
    }
}
