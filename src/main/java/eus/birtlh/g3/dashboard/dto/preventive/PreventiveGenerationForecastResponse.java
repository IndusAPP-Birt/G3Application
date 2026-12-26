package eus.birtlh.g3.dashboard.dto.preventive;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

/**
 * Previsión del próximo preventivo por asignación para hoy y los seis días naturales siguientes.
 *
 * <p>Ambas listas se ordenan por la primera fecha elegible y pueden estar vacías.</p>
 *
 * @param from        fecha de referencia de la previsión
 * @param to          última fecha de la previsión, incluida
 * @param eligibleNow asignaciones cuya primera fecha elegible es hoy o anterior
 * @param upcoming    asignaciones cuya primera fecha elegible es posterior a hoy e igual o anterior a la fecha final
 */
public record PreventiveGenerationForecastResponse(
        @Schema(
                description = "Fecha de referencia de la previsión.",
                example = "2026-12-16"
        )
        LocalDate from,

        @Schema(
                description = "Última fecha de la previsión, incluida.",
                example = "2026-12-22"
        )
        LocalDate to,

        @Schema(
                description = """ 
                        Asignaciones ya elegibles, incluidas las que se vuelven elegibles hoy.
                        La lista se ordena por la primera fecha elegible y puede estar vacía.
                        """
        )
        List<PreventiveGenerationForecastItemResponse> eligibleNow,

        @Schema(
                description = """ 
                        Asignaciones que se vuelven elegibles entre mañana y la fecha final, ambas incluidas.
                        La lista se ordena por la primera fecha elegible y puede estar vacía.
                        """
        )
        List<PreventiveGenerationForecastItemResponse> upcoming
) {
}
