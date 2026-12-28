package eus.birtlh.g3.preventive.exception.plan;

/**
 * Indica que no existe un plan preventivo con el ID solicitado.
 */
public class PreventivePlanNotFoundException extends RuntimeException {

    /**
     * Crea la excepción con el detalle del plan preventivo no encontrado.
     *
     * @param message detalle del error
     */
    public PreventivePlanNotFoundException(String message) {
        super(message);
    }
}
