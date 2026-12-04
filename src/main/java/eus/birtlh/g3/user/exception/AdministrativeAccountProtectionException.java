package eus.birtlh.g3.user.exception;

/**
 * Se lanza cuando una actualización vulnera las reglas de protección de las cuentas
 * administrativas.
 */
public class AdministrativeAccountProtectionException extends RuntimeException {

    /**
     * Crea la excepción con el detalle de la regla administrativa vulnerada.
     *
     * @param message descripción del conflicto detectado
     */
    public AdministrativeAccountProtectionException(String message) {
        super(message);
    }
}
