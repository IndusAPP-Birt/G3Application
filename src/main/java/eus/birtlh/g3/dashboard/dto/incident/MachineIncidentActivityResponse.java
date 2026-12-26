package eus.birtlh.g3.dashboard.dto.incident;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

/**
 * Recuentos de incidencias comunicadas por máquina en un periodo.
 *
 * @param from     fecha inicial del periodo, incluida
 * @param to       fecha final del periodo, incluida
 * @param machines todas las máquinas, incluidas las que tienen cero incidencias, ordenadas por recuento
 *                 descendente y por ID ascendente en caso de empate
 */
public record MachineIncidentActivityResponse(
        @Schema(
                description = "Fecha inicial del periodo, incluida.",
                example = "2026-12-14"
        )
        LocalDate from,

        @Schema(
                description = "Fecha final del periodo, incluida.",
                example = "2026-12-18"
        )
        LocalDate to,

        @Schema(
                description = """ 
                        Todas las máquinas, incluidas las que tienen cero incidencias.
                        La lista se ordena por recuento descendente y, en caso de empate, por ID ascendente.
                        """
        )
        List<MachineIncidentCountResponse> machines
) {
}
