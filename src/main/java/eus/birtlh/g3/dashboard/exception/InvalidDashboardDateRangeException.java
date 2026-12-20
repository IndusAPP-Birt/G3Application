package eus.birtlh.g3.dashboard.exception;

/**
 * Indica que falta una de las fechas del periodo del dashboard o que el rango está invertido.
 */
public class InvalidDashboardDateRangeException extends RuntimeException {
    /**
     * Crea la excepción con el motivo del rechazo del rango.
     *
     * @param message motivo que se devuelve al cliente
     */
    public InvalidDashboardDateRangeException(String message) {
        super(message);
    }
}
