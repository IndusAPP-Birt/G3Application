package eus.birtlh.g3.preventive.exception.assignment;

/**
 * Indica que se intenta crear una segunda asignación para la misma pareja de plantilla
 * preventiva y máquina.
 */
public class PreventivePlanAssignmentAlreadyExistsException extends RuntimeException {

    /**
     * Crea la excepción con el detalle de la pareja duplicada.
     *
     * @param message detalle del error
     */
    public PreventivePlanAssignmentAlreadyExistsException(String message) {
        super(message);
    }
}
