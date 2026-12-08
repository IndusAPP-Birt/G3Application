package eus.birtlh.g3.machine.exception;

/**
 * Indica que no se ha encontrado una máquina necesaria para la operación.
 */
public class MachineNotFoundException extends RuntimeException {

    /**
     * Crea la excepción con el detalle de la máquina no encontrada.
     *
     * @param message detalle del error
     */
    public MachineNotFoundException(String message) {
        super(message);
    }
}
