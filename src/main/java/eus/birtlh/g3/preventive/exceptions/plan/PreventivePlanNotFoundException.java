package eus.birtlh.g3.preventive.exceptions.plan;

/**
 * Indica que no existe un plan preventivo con el ID o el código funcional solicitado.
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
