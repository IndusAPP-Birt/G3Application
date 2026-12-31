package eus.birtlh.g3.user;

import org.jetbrains.annotations.Contract;

/**
 * Límites de longitud para la validación de los datos de usuario y para las columnas
 * que los almacenan.
 */
public final class UserValidationConstraints {

    /** Longitud mínima permitida para el nombre. */
    public static final int MIN_NAME_LENGTH = 2;

    /** Longitud máxima permitida para el nombre. */
    public static final int MAX_NAME_LENGTH = 100;

    /** Longitud mínima permitida para los apellidos, si se indican. */
    public static final int MIN_LAST_NAME_LENGTH = 2;

    /** Longitud máxima permitida para los apellidos. */
    public static final int MAX_LAST_NAME_LENGTH = 100;

    /** Longitud máxima permitida para la dirección de correo electrónico. */
    public static final int MAX_EMAIL_LENGTH = 254;

    /** Longitud mínima de la contraseña introducida por el usuario. */
    public static final int MIN_PASSWORD_LENGTH = 8;

    /** Longitud máxima de la contraseña introducida por el usuario. */
    public static final int MAX_PASSWORD_LENGTH = 64;

    /** Longitud de la columna que almacena el hash de la contraseña. */
    public static final int MAX_PASSWORD_HASH_LENGTH = 255;

    /**
     * Impide la instanciación de esta clase de constantes.
     */
    @Contract(pure = true)
    private UserValidationConstraints() {
    }
}
