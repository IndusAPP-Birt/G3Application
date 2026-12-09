package eus.birtlh.g3.common.dto;

/**
 * Opción de catálogo devuelta por la API.
 *
 * @param code        código que identifica la opción
 * @param description texto descriptivo que se muestra al usuario
 */
public record CatalogOptionResponse(
        String code,
        String description
) {
}
