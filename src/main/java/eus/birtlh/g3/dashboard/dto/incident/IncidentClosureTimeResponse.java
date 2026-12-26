package eus.birtlh.g3.dashboard.dto.incident;

import io.swagger.v3.oas.annotations.media.Schema;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Tiempo mediano de cierre de las incidencias cerradas en un periodo.
 *
 * @param from          fecha inicial del periodo, incluida
 * @param to            fecha final del periodo, incluida
 * @param closedCount   número de incidencias cerradas que se usaron en el cálculo
 * @param medianMinutes mediana del tiempo entre comunicación y cierre, en minutos y redondeada a dos decimales.
 *                      Es {@code null} si no hubo cierres.
 */
public record IncidentClosureTimeResponse(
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
                description = "Número de incidencias cerradas en el periodo. Puede ser cero.",
                example = "8"
        )
        long closedCount,

        @Schema(
                description = """ 
                        Mediana del tiempo entre comunicación y cierre, en minutos y redondeada a dos decimales.
                        Es nula si no hubo cierres.
                        """,
                types = {"number", "null"},
                example = "4320.50"
        )
        BigDecimal medianMinutes
) {
}
