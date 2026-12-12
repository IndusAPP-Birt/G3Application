package eus.birtlh.g3.preventive.exceptions.assignment;

/**
 * Indica que el inspector seleccionado para asumir la responsabilidad está deshabilitado.
 */
public class InspectorDisabledException extends RuntimeException {

    /**
     * Crea la excepción con el detalle del estado no válido del inspector.
     *
     * @param message detalle del error
     */
    public InspectorDisabledException(String message) {
        super(message);
    }
}
