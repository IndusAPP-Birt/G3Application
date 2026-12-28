package eus.birtlh.g3.preventive.exception.assignment;

/**
 * Indica que un inspector autenticado intenta realizar una operación sobre un preventivo que no tiene asignado.
 */
public class InspectorNotAssignedToPreventiveException extends RuntimeException {

    /**
     * Crea la excepción con el detalle de la asignación no autorizada.
     *
     * @param message detalle del error
     */
    public InspectorNotAssignedToPreventiveException(String message) {
        super(message);
    }
}
