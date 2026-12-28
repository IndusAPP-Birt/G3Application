package eus.birtlh.g3.user.dto;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

// TODO: Comprobar qué datos del usuario necesita el frontend en preventivos e incidencias
//  y valorar un DTO resumido para esas respuestas.
/**
 * Perfil de usuario devuelto por la API.
 * También identifica a los usuarios vinculados a preventivos, incidencias y actuaciones.
 *
 * @param id        ID del usuario
 * @param userCode  código funcional único e inmutable del usuario
 * @param name      nombre del usuario
 * @param lastName  apellidos del usuario, opcionales
 * @param email     dirección de correo electrónico del usuario
 * @param role      rol asignado al usuario, con su código y descripción
 * @param enabled   indica si la cuenta está habilitada
 * @param createdAt instante de creación del usuario
 * @param updatedAt instante de la última actualización del usuario
 */
public record UserResponse(
        long id,

        @Schema(
                description = "Código funcional único e inmutable del usuario.",
                example = "USR0000001"
        )
        String userCode,

        String name,
        String lastName,
        String email,
        CatalogOptionResponse role,
        boolean enabled,
        Instant createdAt,
        Instant updatedAt
) {
}
