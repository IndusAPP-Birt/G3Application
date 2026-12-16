package eus.birtlh.g3.dashboard;

import eus.birtlh.g3.dashboard.dto.*;
import eus.birtlh.g3.incident.IncidentSeverity;
import eus.birtlh.g3.incident.IncidentStatus;
import eus.birtlh.g3.incident.repository.IncidentRepository;
import eus.birtlh.g3.preventive.PreventivePlanAssignment;
import eus.birtlh.g3.preventive.PreventiveStatus;
import eus.birtlh.g3.preventive.repository.PreventivePlanAssignmentRepository;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.ToLongBiFunction;

/**
 * Calcula los indicadores de mantenimiento del resumen de administración.
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PreventiveRepository preventiveRepository;
    private final IncidentRepository incidentRepository;
    private final PreventivePlanAssignmentRepository preventivePlanAssignmentRepository;

    @Value("${preventive.generation.zone}")
    private String preventiveZone;

    /**
     * Calcula los recuentos del resumen de administración. Para determinar los preventivos
     * vencidos, usa la fecha actual en la zona horaria configurada para la generación de preventivos.
     *
     * @return indicadores de atención, desgloses por estado y gravedad y carga de trabajo por inspector y técnico
     */
    @Transactional(readOnly = true)
    public AdminDashboardResponse getAdminDashboard() {
        LocalDate today = LocalDate.now(ZoneId.of(preventiveZone));

        long unassignedPreventives = preventiveRepository.countByStatus(
                PreventiveStatus.PENDING
        );
        long overduePreventives = preventiveRepository.countByDueDateBeforeAndStatusNot(
                today, PreventiveStatus.COMPLETED
        );
        long unassignedIncidents = incidentRepository.countByAssignedTechnicianIsNullAndStatusNot(
                IncidentStatus.CLOSED
        );
        IncidentsBySeverityResponse incidentsBySeverity = new IncidentsBySeverityResponse(
                countIncidentsPendingClosure(IncidentSeverity.LOW),
                countIncidentsPendingClosure(IncidentSeverity.MEDIUM),
                countIncidentsPendingClosure(IncidentSeverity.HIGH),
                countIncidentsPendingClosure(IncidentSeverity.CRITICAL)
        );
        long severeIncidentsPendingClosure = incidentsBySeverity.high() + incidentsBySeverity.critical();

        PreventivesByStatusResponse preventivesByStatus = new PreventivesByStatusResponse(
                unassignedPreventives,
                preventiveRepository.countByStatus(PreventiveStatus.ASSIGNED),
                preventiveRepository.countByStatus(PreventiveStatus.IN_PROGRESS),
                preventiveRepository.countByStatus(PreventiveStatus.COMPLETED)
        );

        IncidentsByStatusResponse incidentsByStatus = new IncidentsByStatusResponse(
                incidentRepository.countByStatus(IncidentStatus.OPEN),
                incidentRepository.countByStatus(IncidentStatus.ASSIGNED),
                incidentRepository.countByStatus(IncidentStatus.IN_PROGRESS),
                incidentRepository.countByStatus(IncidentStatus.RESOLVED),
                incidentRepository.countByStatus(IncidentStatus.CLOSED)
        );

        List<InspectorPreventiveWorkloadResponse> inspectorPreventiveWorkload = preventiveRepository
                .findInspectorPreventiveWorkload(PreventiveStatus.ASSIGNED, PreventiveStatus.IN_PROGRESS)
                .stream()
                .map(row -> new InspectorPreventiveWorkloadResponse(
                        row.getInspectorId(),
                        row.getName(),
                        row.getLastName(),
                        row.getAssignedCount(),
                        row.getInProgressCount()
                ))
                .toList();

        List<TechnicianIncidentWorkloadResponse> technicianIncidentWorkload = incidentRepository
                .findTechnicianIncidentWorkload(IncidentStatus.ASSIGNED, IncidentStatus.IN_PROGRESS)
                .stream()
                .map(row -> new TechnicianIncidentWorkloadResponse(
                        row.getTechnicianId(),
                        row.getName(),
                        row.getLastName(),
                        row.getAssignedCount(),
                        row.getInProgressCount()
                ))
                .toList();

        return new AdminDashboardResponse(
                unassignedPreventives,
                overduePreventives,
                unassignedIncidents,
                severeIncidentsPendingClosure,
                preventivesByStatus,
                incidentsByStatus,
                incidentsBySeverity,
                inspectorPreventiveWorkload,
                technicianIncidentWorkload
        );
    }

    /**
     * Cuenta las incidencias por fecha de cierre en doce meses consecutivos, incluido el actual.
     * Los límites de cada mes se calculan en la zona horaria configurada para la generación de preventivos.
     *
     * @return los recuentos en orden cronológico, incluidos los meses sin cierres
     */
    @Transactional(readOnly = true)
    public List<MonthlyClosedIncidentsResponse> getMonthlyClosedIncidents() {
        return countByMonth(
                incidentRepository::countByClosedAtGreaterThanEqualAndClosedAtLessThan,
                MonthlyClosedIncidentsResponse::new
        );
    }

    /**
     * Cuenta los preventivos por fecha de finalización en doce meses consecutivos, incluido el actual.
     * Los límites de cada mes se calculan en la zona horaria configurada para la generación de preventivos.
     *
     * @return los recuentos en orden cronológico, incluidos los meses sin finalizaciones
     */
    @Transactional(readOnly = true)
    public List<MonthlyCompletedPreventivesResponse> getMonthlyCompletedPreventives() {
        return countByMonth(
                preventiveRepository::countByCompletedAtGreaterThanEqualAndCompletedAtLessThan,
                MonthlyCompletedPreventivesResponse::new
        );
    }

    /**
     * Calcula el cumplimiento de los preventivos con vencimiento en los doce meses anteriores al actual.
     * Compara la fecha de finalización con la de vencimiento en la zona horaria configurada para la generación.
     *
     * @return los recuentos y porcentajes en orden cronológico, incluidos los meses sin vencimientos
     */
    @Transactional(readOnly = true)
    public List<MonthlyPreventiveComplianceResponse> getMonthlyPreventiveCompliance() {
        ZoneId zone = ZoneId.of(preventiveZone);
        YearMonth lastMonth = YearMonth.now(zone).minusMonths(1);
        YearMonth firstMonth = lastMonth.minusMonths(11);
        List<MonthlyPreventiveComplianceResponse> result = new ArrayList<>();

        for (YearMonth month = firstMonth; !month.isAfter(lastMonth); month = month.plusMonths(1)) {
            result.add(calculatePreventiveCompliance(month, zone));
        }

        return result;
    }

    /**
     * Consulta el próximo vencimiento de cada asignación cuyo plan y máquina permiten generar preventivos.
     * Usa la zona horaria configurada para la generación y separa las asignaciones ya elegibles
     * de las que podrán generar su próximo preventivo en los seis días naturales siguientes.
     *
     * @return las fechas de la previsión y las dos listas, ordenadas por la primera fecha elegible
     */
    @Transactional(readOnly = true)
    public PreventiveGenerationForecastResponse getPreventiveGenerationForecast() {
        LocalDate from = LocalDate.now(ZoneId.of(preventiveZone));
        LocalDate to = from.plusDays(6);
        List<PreventiveGenerationForecastItemResponse> eligibleNow = new ArrayList<>();
        List<PreventiveGenerationForecastItemResponse> upcoming = new ArrayList<>();

        int pageNumber = 0;
        Page<PreventivePlanAssignment> assignments;

        do {
            assignments = preventivePlanAssignmentRepository.findByActive(
                    true, PageRequest.of(pageNumber, 100, Sort.by("id"))
            );

            for (PreventivePlanAssignment assignment : assignments) {
                if (!assignment.isGenerationEnabled()) {
                    continue;
                }

                LocalDate eligibleFrom = assignment.firstEligibleGenerationDate();
                if (eligibleFrom.isAfter(to)) {
                    continue;
                }

                PreventiveGenerationForecastItemResponse item = new PreventiveGenerationForecastItemResponse(
                        assignment.getId(),
                        assignment.getMachine().getName(),
                        assignment.getPreventivePlan().getName(),
                        assignment.getNextDueDate(),
                        eligibleFrom
                );

                if (eligibleFrom.isAfter(from)) {
                    upcoming.add(item);
                } else {
                    eligibleNow.add(item);
                }
            }

            pageNumber++;
        } while (assignments.hasNext());

        Comparator<PreventiveGenerationForecastItemResponse> byEligibleDate =
                Comparator.comparing(PreventiveGenerationForecastItemResponse::eligibleFrom);
        eligibleNow.sort(byEligibleDate);
        upcoming.sort(byEligibleDate);

        return new PreventiveGenerationForecastResponse(from, to, eligibleNow, upcoming);
    }

    /**
     * Cuenta las incidencias comunicadas y cerradas hoy y durante los seis días naturales anteriores.
     * Usa la zona horaria configurada para la generación de preventivos.
     *
     * @return las fechas inicial y final, ambas incluidas, y los dos recuentos del periodo
     */
    @Transactional(readOnly = true)
    public WeeklyIncidentActivityResponse getWeeklyIncidentActivity() {
        ZoneId zone = ZoneId.of(preventiveZone);
        LocalDate to = LocalDate.now(zone);
        LocalDate from = to.minusDays(6);

        Instant fromInclusive = from.atStartOfDay(zone).toInstant();
        Instant toExclusive = to.plusDays(1).atStartOfDay(zone).toInstant();

        long reportedCount = incidentRepository.countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(
                fromInclusive, toExclusive
        );
        long closedCount = incidentRepository.countByClosedAtGreaterThanEqualAndClosedAtLessThan(
                fromInclusive, toExclusive
        );

        return new WeeklyIncidentActivityResponse(from, to, reportedCount, closedCount);
    }

    /**
     * Cuenta los preventivos generados y completados hoy y durante los seis días naturales anteriores.
     * Usa la zona horaria configurada para la generación de preventivos.
     *
     * @return las fechas inicial y final, ambas incluidas, y los dos recuentos del periodo
     */
    @Transactional(readOnly = true)
    public WeeklyPreventiveActivityResponse getWeeklyPreventiveActivity() {
        ZoneId zone = ZoneId.of(preventiveZone);
        LocalDate to = LocalDate.now(zone);
        LocalDate from = to.minusDays(6);

        Instant fromInclusive = from.atStartOfDay(zone).toInstant();
        Instant toExclusive = to.plusDays(1).atStartOfDay(zone).toInstant();

        long generatedCount = preventiveRepository.countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(
                fromInclusive, toExclusive
        );
        long completedCount = preventiveRepository.countByCompletedAtGreaterThanEqualAndCompletedAtLessThan(
                fromInclusive, toExclusive
        );

        return new WeeklyPreventiveActivityResponse(from, to, generatedCount, completedCount);
    }

    /**
     * Cuenta las incidencias sin cerrar de la gravedad indicada, incluidas las resueltas.
     *
     * @param severity gravedad con la que filtrar
     * @return número de incidencias que cumplen ambos criterios
     */
    private long countIncidentsPendingClosure(IncidentSeverity severity) {
        return incidentRepository.countBySeverityInAndStatusNot(
                EnumSet.of(severity),
                IncidentStatus.CLOSED
        );
    }

    /**
     * Calcula un recuento para cada uno de los últimos doce meses, incluido el actual.
     *
     * @param <T>            tipo de la fila de respuesta
     * @param countInPeriod  consulta que cuenta desde el inicio del mes incluido hasta el inicio del siguiente excluido
     * @param createResponse función que crea una fila con el mes y su recuento
     * @return doce filas en orden cronológico
     */
    private <T> List<T> countByMonth(
            ToLongBiFunction<Instant, Instant> countInPeriod,
            BiFunction<String, Long, T> createResponse
    ) {
        ZoneId zone = ZoneId.of(preventiveZone);
        YearMonth currentMonth = YearMonth.now(zone);
        YearMonth firstMonth = currentMonth.minusMonths(11);
        List<T> result = new ArrayList<>();

        for (YearMonth month = firstMonth; !month.isAfter(currentMonth); month = month.plusMonths(1)) {
            Instant fromInclusive = month.atDay(1).atStartOfDay(zone).toInstant();
            Instant toExclusive = month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant();

            long count = countInPeriod.applyAsLong(fromInclusive, toExclusive);
            result.add(createResponse.apply(month.toString(), count));
        }

        return result;
    }

    /**
     * Clasifica los preventivos que vencían en el mes según su fecha de finalización.
     * Completar un preventivo el día del vencimiento cuenta como hacerlo a tiempo.
     *
     * @param month mes de vencimiento, ya terminado
     * @param zone  zona horaria en la que se interpreta la fecha de finalización
     * @return recuentos del mes y porcentaje a tiempo, redondeado a dos decimales o nulo si no hubo vencimientos
     */
    private MonthlyPreventiveComplianceResponse calculatePreventiveCompliance(YearMonth month, ZoneId zone) {
        LocalDate fromInclusive = month.atDay(1);
        LocalDate toExclusive = month.plusMonths(1).atDay(1);

        List<PreventiveRepository.PreventiveComplianceRow> preventives = preventiveRepository
                .findByDueDateGreaterThanEqualAndDueDateLessThan(fromInclusive, toExclusive);

        long dueCount = preventives.size();
        long completedOnTimeCount = 0;
        long completedLateCount = 0;
        long overdueIncompleteCount = 0;

        for (var preventive : preventives) {
            Instant completedAt = preventive.getCompletedAt();

            if (completedAt == null) {
                overdueIncompleteCount++;
            } else if (completedAt.atZone(zone).toLocalDate().isAfter(preventive.getDueDate())) {
                completedLateCount++;
            } else {
                completedOnTimeCount++;
            }
        }

        BigDecimal onTimePercentage = null;
        if (dueCount > 0) {
            onTimePercentage = BigDecimal.valueOf(completedOnTimeCount)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(dueCount), 2, RoundingMode.HALF_UP);
        }

        return new MonthlyPreventiveComplianceResponse(
                month.toString(),
                dueCount,
                completedOnTimeCount,
                completedLateCount,
                overdueIncompleteCount,
                onTimePercentage
        );
    }
}
