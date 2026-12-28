package eus.birtlh.g3.common;

import org.jetbrains.annotations.Contract;

/**
 * Límites y valores predeterminados de la paginación de la API. La primera página es la 0.
 */
public final class PaginationConstants {

    // TODO: Usar int para MIN_PAGE y MIN_PAGE_SIZE, igual que en los controladores y MAX_PAGE_SIZE.
    /**
     * Número mínimo de página admitido.
     */
    public static final long MIN_PAGE = 0;

    /**
     * Tamaño mínimo de página admitido.
     */
    public static final long MIN_PAGE_SIZE = 1;

    /**
     * Tamaño máximo de página admitido.
     */
    public static final int MAX_PAGE_SIZE = 100;

    /**
     * Número de página predeterminado para el parámetro HTTP {@code page}.
     */
    public static final String DEFAULT_PAGE_VALUE = "0";

    /**
     * Número de elementos por página predeterminado para el parámetro HTTP {@code size}.
     */
    public static final String DEFAULT_PAGE_SIZE_VALUE = "20";

    /**
     * Impide la instanciación de esta clase de constantes.
     */
    @Contract(pure = true)
    private PaginationConstants() {
    }
}
