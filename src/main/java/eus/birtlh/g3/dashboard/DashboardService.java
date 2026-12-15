package eus.birtlh.g3.dashboard;

import eus.birtlh.g3.dashboard.dto.AdminDashboardResponse;
import eus.birtlh.g3.dashboard.dto.IncidentsBySeverityResponse;
import eus.birtlh.g3.dashboard.dto.IncidentsByStatusResponse;
import eus.birtlh.g3.dashboard.dto.PreventivesByStatusResponse;
import eus.birtlh.g3.incident.IncidentSeverity;
import eus.birtlh.g3.incident.IncidentStatus;
import eus.birtlh.g3.incident.repository.IncidentRepository;
import eus.birtlh.g3.preventive.PreventiveStatus;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumSet;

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
     * @return indicadores de atención, recuentos de preventivos e incidencias por estado
     *         y recuentos por gravedad de las incidencias sin cerrar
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

        return new AdminDashboardResponse(
                unassignedPreventives,
                overduePreventives,
                unassignedIncidents,
                severeIncidentsPendingClosure,
                preventivesByStatus,
                incidentsByStatus,
                incidentsBySeverity
        );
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
