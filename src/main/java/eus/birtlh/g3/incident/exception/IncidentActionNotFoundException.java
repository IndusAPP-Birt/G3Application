package eus.birtlh.g3.incident.exception;

/**
 * Indica que no existe una actuación con el código solicitado o con el ID indicado
 * dentro de la incidencia consultada.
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
