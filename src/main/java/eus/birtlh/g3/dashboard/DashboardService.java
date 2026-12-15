package eus.birtlh.g3.dashboard;

import eus.birtlh.g3.dashboard.dto.*;
import eus.birtlh.g3.incident.IncidentSeverity;
import eus.birtlh.g3.incident.IncidentStatus;
import eus.birtlh.g3.incident.repository.IncidentRepository;
import eus.birtlh.g3.preventive.PreventiveStatus;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Calcula los indicadores de mantenimiento del resumen de administración.
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PreventiveRepository preventiveRepository;
    private final IncidentRepository incidentRepository;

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
        ZoneId zone = ZoneId.of(preventiveZone);
        YearMonth currentMonth = YearMonth.now(zone);
        YearMonth firstMonth = currentMonth.minusMonths(11);
        List<MonthlyClosedIncidentsResponse> result = new ArrayList<>();

        for (YearMonth month = firstMonth; !month.isAfter(currentMonth); month = month.plusMonths(1)) {
            Instant fromInclusive = month.atDay(1).atStartOfDay(zone).toInstant();
            Instant toExclusive = month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant();

            long closedCount = incidentRepository.countByClosedAtGreaterThanEqualAndClosedAtLessThan(
                    fromInclusive, toExclusive
            );
            result.add(new MonthlyClosedIncidentsResponse(month.toString(), closedCount));
        }

        return result;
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
}
