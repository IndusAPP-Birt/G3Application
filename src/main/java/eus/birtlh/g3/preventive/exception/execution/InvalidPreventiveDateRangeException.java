package eus.birtlh.g3.preventive.exception.execution;

/**
 * Indica que la fecha inicial del rango solicitado es posterior a la fecha final.
 */
public class InvalidPreventiveDateRangeException extends RuntimeException {

    /**
     * Crea la excepción con el detalle del rango de fechas inválido.
     *
     * @param message detalle del error
     */
    public InvalidPreventiveDateRangeException(String message) {
        super(message);
    }
}
