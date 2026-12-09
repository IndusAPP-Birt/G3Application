package eus.birtlh.g3.incident.exception;

/**
 * Indica que no se ha encontrado una actuación por su código funcional o por su ID dentro
 * de la incidencia consultada.
 */
public class IncidentActionNotFoundException extends RuntimeException {

    /**
     * Crea la excepción con el detalle de la búsqueda.
     *
     * @param message detalle de la actuación que se intentó localizar
     */
    public IncidentActionNotFoundException(String message) {
        super(message);
    }
}
