package eus.birtlh.g3.preventive.exceptions.execution;

/**
 * Indica que no existe un preventivo con el ID o el código funcional solicitado.
 */
public class PreventiveNotFoundException extends RuntimeException {

    /**
     * Crea la excepción con el detalle del preventivo no encontrado.
     *
     * @param message detalle del error
     */
    public PreventiveNotFoundException(String message) {
        super(message);
    }
}
