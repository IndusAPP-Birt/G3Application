package eus.birtlh.g3.machine.exception;

import eus.birtlh.g3.machine.MachineStatus;

/**
 * Indica que la máquina debe estar en estado {@link MachineStatus#ACTIVE} para crear o activar una asignación de plan preventivo.
 */
public class MachineNotActiveException extends RuntimeException {

    /**
     * Crea la excepción con el detalle del estado requerido para la operación.
     *
     * @param message mensaje que explica el requisito de estado de la máquina
     */
    public MachineNotActiveException(String message) {
        super(message);
    }
}
