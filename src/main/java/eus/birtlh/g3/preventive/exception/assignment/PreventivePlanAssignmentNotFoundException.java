package eus.birtlh.g3.preventive.exception.assignment;

/**
 * Indica que no existe una asignación con el ID solicitado.
 */
public class PreventivePlanAssignmentNotFoundException extends RuntimeException {

    /**
     * Crea la excepción con el detalle de la asignación no encontrada.
     *
     * @param message detalle del error
     */
    public PreventivePlanAssignmentNotFoundException(String message) {
        super(message);
    }
}
