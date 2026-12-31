package eus.birtlh.g3.machine.dto;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Datos de una máquina industrial devueltos por la API.
 *
 * @param id             ID de la máquina
 * @param assetCode      código patrimonial único de la máquina
 * @param name           nombre descriptivo de la máquina
 * @param manufacturer   fabricante de la máquina, opcional
 * @param model          modelo de la máquina, opcional
 * @param serialNumber   número de serie de la máquina, opcional
 * @param location       ubicación de la máquina, opcional
 * @param commissionedAt fecha de puesta en servicio de la máquina
 * @param status         estado operativo de la máquina, con su código y descripción
 * @param createdAt      instante de creación del registro de la máquina
 * @param updatedAt      instante de la última actualización del registro de la máquina
 */
public record MachineResponse(
        long id,

        @Schema(
                description = "Código patrimonial único de la máquina.",
                example = "MAQ-0001"
        )
        String assetCode,

        String name,
        String manufacturer,
        String model,
        String serialNumber,
        String location,
        LocalDate commissionedAt,

        @Schema(
                description = "Estado operativo de la máquina, con su código y descripción."
        )
        CatalogOptionResponse status,

        Instant createdAt,
        Instant updatedAt
) {
}
