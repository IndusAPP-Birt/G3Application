package eus.birtlh.g3.incident.exception;

/**
 * Indica que el usuario seleccionado para la incidencia carece del rol de técnico de mantenimiento
 * o tiene la cuenta deshabilitada.
 */
public class UserIsNotMaintenanceTechnicianException extends RuntimeException {

    /**
     * Crea la excepción con el motivo por el que el usuario no puede ser asignado.
     *
     * @param message mensaje descriptivo del error
     */
    public UserIsNotMaintenanceTechnicianException(String message) {
        super(message);
    }
}
