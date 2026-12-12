package eus.birtlh.g3.common.dto;

import java.util.List;

/**
 * Página de resultados devuelta por la API.
 *
 * @param <T>           tipo de los elementos de la página
 * @param content       lista de elementos de la página actual, que puede estar vacía
 * @param page          número de página. La primera página es la 0.
 * @param size          número máximo de elementos por página
 * @param totalElements número total de elementos que cumplen los filtros de la consulta
 * @param totalPages    número total de páginas para el tamaño solicitado
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
