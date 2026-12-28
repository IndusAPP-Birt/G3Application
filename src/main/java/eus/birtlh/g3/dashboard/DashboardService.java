package eus.birtlh.g3.dashboard;

import eus.birtlh.g3.dashboard.dto.incident.IncidentClosureTimeResponse;
import eus.birtlh.g3.dashboard.dto.incident.MachineIncidentActivityResponse;
import eus.birtlh.g3.dashboard.dto.incident.MachineIncidentCountResponse;
import eus.birtlh.g3.dashboard.dto.incident.MonthlyClosedIncidentsResponse;
import eus.birtlh.g3.dashboard.dto.incident.WeeklyIncidentActivityResponse;
import eus.birtlh.g3.dashboard.dto.location.LocationMachinesResponse;
import eus.birtlh.g3.dashboard.dto.location.MachineMaintenanceSummaryResponse;
import eus.birtlh.g3.dashboard.dto.preventive.MonthlyCompletedPreventivesResponse;
import eus.birtlh.g3.dashboard.dto.preventive.MonthlyPreventiveComplianceResponse;
import eus.birtlh.g3.dashboard.dto.preventive.PreventiveGenerationForecastItemResponse;
import eus.birtlh.g3.dashboard.dto.preventive.PreventiveGenerationForecastResponse;
import eus.birtlh.g3.dashboard.dto.preventive.WeeklyPreventiveActivityResponse;
import eus.birtlh.g3.dashboard.dto.summary.AdminDashboardResponse;
import eus.birtlh.g3.dashboard.dto.summary.IncidentsBySeverityResponse;
import eus.birtlh.g3.dashboard.dto.summary.IncidentsByStatusResponse;
import eus.birtlh.g3.dashboard.dto.summary.InspectorPreventiveWorkloadResponse;
import eus.birtlh.g3.dashboard.dto.summary.PreventivesByStatusResponse;
import eus.birtlh.g3.dashboard.dto.summary.TechnicianIncidentWorkloadResponse;
import eus.birtlh.g3.dashboard.dto.work.InspectorWorkResponse;
import eus.birtlh.g3.dashboard.dto.work.MyWorkResponse;
import eus.birtlh.g3.dashboard.dto.work.TechnicianWorkResponse;
import eus.birtlh.g3.dashboard.exception.InvalidDashboardDateRangeException;
import eus.birtlh.g3.incident.IncidentSeverity;
import eus.birtlh.g3.incident.IncidentStatus;
import eus.birtlh.g3.incident.repository.IncidentRepository;
import eus.birtlh.g3.machine.repository.MachineRepository;
import eus.birtlh.g3.preventive.PreventivePlanAssignment;
import eus.birtlh.g3.preventive.PreventiveStatus;
import eus.birtlh.g3.preventive.repository.PreventivePlanAssignmentRepository;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.exception.UserAccessDeniedException;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiFunction;
import java.util.function.ToLongBiFunction;

/**
 * Calcula los indicadores de mantenimiento y los recuentos del trabajo asignado.
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PreventiveRepository preventiveRepository;
    private final IncidentRepository incidentRepository;
    private final PreventivePlanAssignmentRepository preventivePlanAssignmentRepository;
    private final MachineRepository machineRepository;

    @Value("${preventive.generation.zone}")
    private String preventiveZone;

    /**
     * Obtiene los recuentos de Mi trabajo correspondientes al rol autenticado.
     *
     * @param email correo electrónico del usuario autenticado
     * @param role  rol del usuario autenticado
     * @return los recuentos del inspector o del técnico y el otro bloque a nulo
     * @throws UserAccessDeniedException si el rol es administrador
     */
    @Transactional(readOnly = true)
    public MyWorkResponse getMyWork(String email, @NonNull Role role) {
        return switch (role) {
            case ROLE_INSPECTOR -> new MyWorkResponse(getInspectorWork(email), null);
            case ROLE_MAINTENANCE_TECHNICIAN -> new MyWorkResponse(null, getTechnicianWork(email));
            case ROLE_ADMINISTRATOR -> throw new UserAccessDeniedException(
                    "Mi trabajo está disponible para inspectores y técnicos de mantenimiento."
            );
        };
    }

    /**
     * Calcula los recuentos del resumen de administración. Para determinar los preventivos
     * vencidos, usa la fecha actual en la zona horaria configurada para la generación de preventivos.
     *
     * @return indicadores de atención, desgloses por estado y gravedad y carga de trabajo por inspector y técnico
     */
    @Transactional(readOnly = true)
    public AdminDashboardResponse getAdminDashboard() {
        // TODO: Medir el coste de las consultas del resumen y valorar agrupar los recuentos en la base de datos.
        LocalDate today = LocalDate.now(ZoneId.of(preventiveZone));

        long unassignedPreventives = preventiveRepository.countByStatus(PreventiveStatus.PENDING);
        long overduePreventives = preventiveRepository.countByDueDateBeforeAndStatusNot(
                today,
                PreventiveStatus.COMPLETED
        );
        long unassignedIncidents = incidentRepository.countByAssignedTechnicianIsNullAndStatusNot(IncidentStatus.CLOSED);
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
     * Agrupa todas las máquinas por su ubicación actual y ordena cada grupo por código patrimonial.
     *
     * @return grupos ordenados por ubicación con los totales históricos de cada máquina.
     *         El grupo sin ubicación se representa con {@code null} y aparece al final.
     */
    @Transactional(readOnly = true)
    public List<LocationMachinesResponse> getMachinesByLocation() {
        Map<String, List<MachineMaintenanceSummaryResponse>> machinesByLocation =
                new TreeMap<>(Comparator.nullsLast(Comparator.naturalOrder()));

        for (var row : machineRepository.findMaintenanceCountsByMachine()) {
            String location = row.getLocation();

            if (location == null || location.isBlank()) {
                location = null;
            } else {
                location = location.strip();
            }

            var machine = new MachineMaintenanceSummaryResponse(
                    row.getMachineId(),
                    row.getAssetCode(),
                    row.getMachineName(),
                    row.getPreventiveCount(),
                    row.getIncidentCount()
            );

            machinesByLocation.computeIfAbsent(location, key -> new ArrayList<>()).add(machine);
        }

        return machinesByLocation.entrySet().stream()
                .map(entry -> new LocationMachinesResponse(
                        entry.getKey(),
                        entry.getValue().stream()
                                .sorted(Comparator.comparing(MachineMaintenanceSummaryResponse::assetCode))
                                .toList()
                ))
                .toList();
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
     * Cuenta las incidencias comunicadas y cerradas en la semana laboral actual o en el rango solicitado.
     *
     * @param from fecha inicial incluida o {@code null} junto con {@code to} para usar la semana laboral
     * @param to   fecha final incluida o {@code null} junto con {@code from} para usar la semana laboral
     * @return las fechas inicial y final, ambas incluidas, y los dos recuentos del periodo
     * @throws InvalidDashboardDateRangeException si se indica una sola fecha o el rango está invertido
     */
    @Transactional(readOnly = true)
    public WeeklyIncidentActivityResponse getWeeklyIncidentActivity(LocalDate from, LocalDate to) {
        ActivityPeriod period = resolveActivityPeriod(from, to);

        long reportedCount = incidentRepository.countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(
                period.fromInclusive(),
                period.toExclusive()
        );
        long closedCount = incidentRepository.countByClosedAtGreaterThanEqualAndClosedAtLessThan(
                period.fromInclusive(),
                period.toExclusive()
        );

        return new WeeklyIncidentActivityResponse(
                period.from(),
                period.to(),
                reportedCount,
                closedCount
        );
    }

    /**
     * Calcula la mediana del tiempo transcurrido entre la comunicación y el cierre de las incidencias cerradas en el periodo.
     *
     * @param from fecha inicial incluida o {@code null} junto con {@code to} para usar la semana laboral
     * @param to   fecha final incluida o {@code null} junto con {@code from} para usar la semana laboral
     * @return las fechas, el número de cierres y la mediana en minutos redondeada a dos decimales,
     *         o {@code null} como mediana si no hubo cierres
     * @throws InvalidDashboardDateRangeException si se indica una sola fecha o el rango está invertido
     */
    @Transactional(readOnly = true)
    public IncidentClosureTimeResponse getIncidentClosureTime(LocalDate from, LocalDate to) {
        ActivityPeriod period = resolveActivityPeriod(from, to);

        // TODO: Valorar un límite para el rango o calcular la mediana en la base de datos.
        long[] durationsInMillis = incidentRepository
                .findByClosedAtGreaterThanEqualAndClosedAtLessThan(
                        period.fromInclusive(),
                        period.toExclusive()
                )
                .stream()
                .mapToLong(row -> Duration.between(row.getCreatedAt(), row.getClosedAt()).toMillis())
                .sorted()
                .toArray();

        return new IncidentClosureTimeResponse(
                period.from(),
                period.to(),
                durationsInMillis.length,
                calculateMedianMinutes(durationsInMillis)
        );
    }

    /**
     * Cuenta las incidencias comunicadas por máquina en la semana laboral actual o en el rango solicitado.
     *
     * @param from fecha inicial incluida o {@code null} junto con {@code to} para usar la semana laboral
     * @param to   fecha final incluida o {@code null} junto con {@code from} para usar la semana laboral
     * @return las fechas y el recuento de todas las máquinas, incluidas las que tienen cero incidencias
     * @throws InvalidDashboardDateRangeException si se indica una sola fecha o el rango está invertido
     */
    @Transactional(readOnly = true)
    public MachineIncidentActivityResponse getMachineIncidentActivity(LocalDate from, LocalDate to) {
        ActivityPeriod period = resolveActivityPeriod(from, to);

        List<MachineIncidentCountResponse> machines = incidentRepository
                .findMachinesByReportedIncidentCount(period.fromInclusive(), period.toExclusive())
                .stream()
                .map(row -> new MachineIncidentCountResponse(
                        row.getMachineId(),
                        row.getAssetCode(),
                        row.getMachineName(),
                        row.getLocation(),
                        row.getIncidentCount()
                ))
                .toList();

        return new MachineIncidentActivityResponse(
                period.from(),
                period.to(),
                machines
        );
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
                    true,
                    PageRequest.of(pageNumber, 100, Sort.by("id"))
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

        return new PreventiveGenerationForecastResponse(
                from,
                to,
                eligibleNow,
                upcoming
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
     * Cuenta los preventivos generados y completados en la semana laboral actual o en el rango solicitado.
     *
     * @param from fecha inicial incluida o {@code null} junto con {@code to} para usar la semana laboral
     * @param to   fecha final incluida o {@code null} junto con {@code from} para usar la semana laboral
     * @return las fechas inicial y final, ambas incluidas, y los dos recuentos del periodo
     * @throws InvalidDashboardDateRangeException si se indica una sola fecha o el rango está invertido
     */
    @Transactional(readOnly = true)
    public WeeklyPreventiveActivityResponse getWeeklyPreventiveActivity(LocalDate from, LocalDate to) {
        ActivityPeriod period = resolveActivityPeriod(from, to);

        long generatedCount = preventiveRepository.countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(
                period.fromInclusive(),
                period.toExclusive()
        );
        long completedCount = preventiveRepository.countByCompletedAtGreaterThanEqualAndCompletedAtLessThan(
                period.fromInclusive(),
                period.toExclusive()
        );

        return new WeeklyPreventiveActivityResponse(
                period.from(),
                period.to(),
                generatedCount,
                completedCount
        );
    }

    /**
     * Calcula el cumplimiento de los doce meses anteriores al actual con los filtros de máquina y plan indicados.
     *
     * @param machineId        ID de la máquina o {@code null} para consultar todas
     * @param preventivePlanId ID del plan preventivo o {@code null} para consultar todos
     * @return los recuentos y porcentajes en orden cronológico, incluidos los meses sin vencimientos
     */
    @Transactional(readOnly = true)
    public List<MonthlyPreventiveComplianceResponse> getMonthlyPreventiveCompliance(
            Long machineId,
            Long preventivePlanId
    ) {
        ZoneId zone = ZoneId.of(preventiveZone);
        YearMonth lastMonth = YearMonth.now(zone).minusMonths(1);
        YearMonth firstMonth = lastMonth.minusMonths(11);
        List<MonthlyPreventiveComplianceResponse> result = new ArrayList<>();

        for (YearMonth month = firstMonth; !month.isAfter(lastMonth); month = month.plusMonths(1)) {
            result.add(calculatePreventiveCompliance(
                    month,
                    zone,
                    machineId,
                    preventivePlanId
            ));
        }

        return result;
    }

    /**
     * Cuenta los preventivos asignados al inspector y las incidencias a su cargo que requieren asignación o revisión.
     *
     * @param email correo electrónico del inspector
     * @return recuentos de preventivos sin iniciar, en curso y vencidos, e incidencias sin técnico o pendientes de revisión
     */
    private @NonNull InspectorWorkResponse getInspectorWork(String email) {
        LocalDate today = LocalDate.now(ZoneId.of(preventiveZone));

        long assignedPreventives = preventiveRepository.countByAssignedInspectorEmailAndStatus(
                email,
                PreventiveStatus.ASSIGNED
        );
        long inProgressPreventives = preventiveRepository.countByAssignedInspectorEmailAndStatus(
                email,
                PreventiveStatus.IN_PROGRESS
        );
        long overduePreventives = preventiveRepository.countByAssignedInspectorEmailAndDueDateBeforeAndStatusNot(
                email,
                today,
                PreventiveStatus.COMPLETED
        );
        long incidentsAwaitingTechnician = incidentRepository.countByResponsibleInspectorEmailAndStatus(
                email,
                IncidentStatus.OPEN
        );
        long incidentsAwaitingReview = incidentRepository.countByResponsibleInspectorEmailAndStatus(
                email,
                IncidentStatus.RESOLVED
        );

        return new InspectorWorkResponse(
                assignedPreventives,
                inProgressPreventives,
                overduePreventives,
                incidentsAwaitingTechnician,
                incidentsAwaitingReview
        );
    }

    /**
     * Cuenta las incidencias asignadas al técnico que todavía requieren trabajo.
     *
     * <p>Para el recuento tras un rechazo, se comprueba si hay una actuación de tipo
     * {@code WORK_PERFORMED} posterior al último rechazo de la resolución.</p>
     *
     * @param email correo electrónico del técnico asignado
     * @return recuentos de incidencias sin iniciar, en curso y pendientes de una actuación posterior al rechazo
     */
    private @NonNull TechnicianWorkResponse getTechnicianWork(String email) {
        long assignedIncidents = incidentRepository.countByAssignedTechnicianEmailAndStatus(
                email,
                IncidentStatus.ASSIGNED
        );
        long inProgressIncidents = incidentRepository.countByAssignedTechnicianEmailAndStatus(
                email,
                IncidentStatus.IN_PROGRESS
        );
        long incidentsAwaitingActionAfterRejection =
                incidentRepository.countIncidentsAwaitingActionAfterRejection(
                        email,
                        IncidentStatus.IN_PROGRESS
                );

        return new TechnicianWorkResponse(
                assignedIncidents,
                inProgressIncidents,
                incidentsAwaitingActionAfterRejection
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

    /**
     * Calcula un recuento para cada uno de los últimos doce meses, incluido el actual.
     *
     * @param <T>            tipo de la fila de respuesta
     * @param countInPeriod  consulta que cuenta desde el inicio del mes incluido hasta el inicio del siguiente excluido
     * @param createResponse función que crea una fila con el mes y su recuento
     * @return doce filas en orden cronológico
     */
    private <T> @NonNull List<T> countByMonth(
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
     * Obtiene los límites del rango solicitado o de la semana laboral actual, de lunes a viernes.
     * Usa la zona horaria configurada para la generación de preventivos.
     *
     * @param from fecha inicial incluida o {@code null} si se omiten ambas fechas
     * @param to   fecha final incluida o {@code null} si se omiten ambas fechas
     * @return el periodo con sus fechas e instantes límite
     * @throws InvalidDashboardDateRangeException si se indica una sola fecha o el rango está invertido
     */
    @Contract("_, _ -> new")
    private @NonNull ActivityPeriod resolveActivityPeriod(LocalDate from, LocalDate to) {
        if ((from == null) != (to == null)) {
            throw new InvalidDashboardDateRangeException(
                    "Indica las dos fechas del periodo: from y to."
            );
        }

        ZoneId zone = ZoneId.of(preventiveZone);
        if (from == null) {
            from = LocalDate.now(zone).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            to = from.plusDays(4);
        }

        if (from.isAfter(to)) {
            throw new InvalidDashboardDateRangeException(
                    "La fecha inicial debe ser anterior o igual a la fecha final."
            );
        }

        return new ActivityPeriod(
                from,
                to,
                from.atStartOfDay(zone).toInstant(),
                to.plusDays(1).atStartOfDay(zone).toInstant()
        );
    }

    /**
     * Calcula la mediana de las duraciones y promedia las dos centrales si hay un número par de cierres.
     *
     * @param sortedDurationsInMillis duraciones en milisegundos, ordenadas de menor a mayor
     * @return mediana en minutos redondeada a dos decimales, o {@code null} si no hay duraciones
     */
    private @Nullable BigDecimal calculateMedianMinutes(long @NonNull [] sortedDurationsInMillis) {
        int count = sortedDurationsInMillis.length;
        if (count == 0) {
            return null;
        }

        long lowerMiddle = sortedDurationsInMillis[(count - 1) / 2];
        long upperMiddle = sortedDurationsInMillis[count / 2];

        // TODO: Dividir la suma de las duraciones centrales entre 120_000 con el mismo redondeo final.
        return BigDecimal.valueOf(lowerMiddle)
                .add(BigDecimal.valueOf(upperMiddle))
                .divide(BigDecimal.valueOf(2))
                .divide(BigDecimal.valueOf(60_000), 2, RoundingMode.HALF_UP);
    }

    /**
     * Clasifica los preventivos que vencían en el mes según su fecha de finalización.
     * Completar un preventivo el día del vencimiento cuenta como hacerlo a tiempo.
     *
     * @param month            mes de vencimiento, ya terminado
     * @param zone             zona horaria en la que se interpreta la fecha de finalización
     * @param machineId        ID de la máquina o {@code null} para consultar todas
     * @param preventivePlanId ID del plan preventivo o {@code null} para consultar todos
     * @return recuentos del mes y porcentaje a tiempo, redondeado a dos decimales o nulo si no hubo vencimientos
     */
    @Contract("_, _, _, _ -> new")
    private @NonNull MonthlyPreventiveComplianceResponse calculatePreventiveCompliance(
            @NonNull YearMonth month,
            ZoneId zone,
            Long machineId,
            Long preventivePlanId
    ) {
        LocalDate fromInclusive = month.atDay(1);
        LocalDate toExclusive = month.plusMonths(1).atDay(1);

        List<PreventiveRepository.PreventiveComplianceRow> preventives = preventiveRepository
                .findForMonthlyCompliance(
                        fromInclusive,
                        toExclusive,
                        machineId,
                        preventivePlanId
                );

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

    /**
     * Contiene las fechas que devuelve la API y los instantes que delimitan las consultas.
     *
     * @param from          fecha inicial incluida
     * @param to            fecha final incluida
     * @param fromInclusive inicio del primer día en la zona horaria configurada
     * @param toExclusive   inicio del día posterior a la fecha final en la zona horaria configurada
     */
    private record ActivityPeriod(
            LocalDate from,
            LocalDate to,
            Instant fromInclusive,
            Instant toExclusive
    ) {
    }
}
