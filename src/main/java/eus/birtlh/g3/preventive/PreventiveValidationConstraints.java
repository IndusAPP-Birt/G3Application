package eus.birtlh.g3.preventive;

import org.jetbrains.annotations.Contract;

/**
 * Define los límites de longitud de los datos del plan y del trabajo realizado.
 */
public final class PreventiveValidationConstraints {

    /**
     * Longitud mínima permitida para el nombre de la plantilla preventiva.
     */
    public static final int MIN_NAME_LENGTH = 2;

    /**
     * Longitud máxima permitida para el nombre de la plantilla preventiva.
     */
    public static final int MAX_NAME_LENGTH = 150;

    /**
     * Longitud máxima permitida para la descripción de la plantilla preventiva.
     */
    public static final int MAX_DESCRIPTION_LENGTH = 1_000;

    /**
     * Longitud máxima permitida para el informe de trabajo de una ejecución preventiva.
     */
    public static final int MAX_WORK_PERFORMED_LENGTH = 2_000;

    /**
     * Impide la instanciación de esta clase de constantes.
     */
    @Contract(pure = true)
    private PreventiveValidationConstraints() {
    }
}
