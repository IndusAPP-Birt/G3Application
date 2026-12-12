package eus.birtlh.g3.incident.exception;

/**
 * Indica que la incidencia no está asignada al técnico de mantenimiento que intenta gestionarla.
 */
public class MaintenanceTechnicianNotAssignedToIncidentException extends RuntimeException {

    /**
     * Crea la excepción con el detalle de la falta de asignación.
     *
     * @param message mensaje descriptivo del error
     */
    public MaintenanceTechnicianNotAssignedToIncidentException(String message) {
        super(message);
    }
}
