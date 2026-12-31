package eus.birtlh.g3.preventive.exception.execution;

/**
 * Indica que se intenta completar un preventivo cuyo informe de trabajo falta o está en blanco.
 */
public class PreventiveWorkReportRequiredException extends RuntimeException {

    /**
     * Crea la excepción con el detalle del informe de trabajo requerido.
     *
     * @param message detalle del error
     */
    public PreventiveWorkReportRequiredException(String message) {
        super(message);
    }
}
