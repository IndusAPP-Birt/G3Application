package eus.birtlh.g3.incident.repository;

import eus.birtlh.g3.incident.Incident;
import eus.birtlh.g3.incident.IncidentSeverity;
import eus.birtlh.g3.incident.IncidentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de persistencia para las entidades {@link Incident}.
 *
 * <p>Proporciona consultas para listar y filtrar incidencias, obtener métricas del dashboard
 * y cargar el preventivo y la máquina que requieren los avisos de asignación.</p>
 */
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    /**
     * Comprueba si ya existe una incidencia con el código funcional indicado.
     *
     * @param incidentCode código funcional que se desea comprobar
     * @return {@code true} si el código ya está asignado y {@code false} en caso contrario
     */
    boolean existsByIncidentCode(String incidentCode);

    // TODO: Medir cuántas consultas adicionales genera la carga del preventivo y los usuarios
    //  al convertir los listados paginados y valorar un @EntityGraph en los más usados.

    /**
     * Busca incidencias cuyo código funcional contiene el texto indicado, sin distinguir entre
     * mayúsculas y minúsculas.
     *
     * @param code     texto que debe contener el código funcional
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    Page<Incident> findByIncidentCodeContainingIgnoreCase(String code, Pageable pageable);

    /**
     * Obtiene una página de incidencias filtradas por estado.
     *
     * @param status   estado de las incidencias que se desean consultar
     * @param pageable configuración de página y ordenación solicitada
     * @return página de incidencias con el estado indicado, que puede estar vacía
     */
    Page<Incident> findByStatus(IncidentStatus status, Pageable pageable);

    /**
     * Obtiene una página de incidencias filtradas por gravedad.
     *
     * @param severity nivel de gravedad de las incidencias que se desean consultar
     * @param pageable configuración de página y ordenación solicitada
     * @return página de incidencias con la gravedad indicada, que puede estar vacía
     */
    Page<Incident> findBySeverity(IncidentSeverity severity, Pageable pageable);

    /**
     * Obtiene una página de incidencias asociadas a un preventivo.
     *
     * @param preventiveId ID del preventivo de origen
     * @param pageable     configuración de página y ordenación solicitada
     * @return página de incidencias vinculadas al preventivo, que puede estar vacía
     */
    Page<Incident> findAllByPreventiveId(Long preventiveId, Pageable pageable);

    /**
     * Busca las incidencias comunicadas en los preventivos de una máquina.
     *
     * @param machineId ID de la máquina con la que filtrar
     * @param pageable  configuración de página, tamaño y orden solicitados
     * @return página de incidencias de la máquina, que puede estar vacía
     */
    Page<Incident> findByPreventivePreventivePlanAssignmentMachineId(Long machineId, Pageable pageable);

    /**
     * Obtiene una página de incidencias asignadas a un técnico concreto.
     *
     * @param technicianId ID del técnico asignado a las incidencias
     * @param pageable     configuración de página y ordenación solicitada
     * @return página de incidencias asignadas al técnico, que puede estar vacía
     */
    Page<Incident> findByAssignedTechnicianId(Long technicianId, Pageable pageable);

    /**
     * Obtiene una página de incidencias asignadas a un técnico de mantenimiento.
     *
     * @param technicianEmail correo electrónico del técnico asignado
     * @param pageable        configuración de página y ordenación solicitada
     * @return página de incidencias asignadas al técnico, que puede estar vacía
     */
    Page<Incident> findByAssignedTechnicianEmail(String technicianEmail, Pageable pageable);

    /**
     * Busca incidencias asignadas al técnico indicado cuyo código funcional contiene el texto de búsqueda,
     * sin distinguir entre mayúsculas y minúsculas.
     *
     * @param technicianEmail correo electrónico del técnico asignado
     * @param code            texto que debe contener el código funcional
     * @param pageable        configuración de página, tamaño y orden solicitados
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    Page<Incident> findByAssignedTechnicianEmailAndIncidentCodeContainingIgnoreCase(
            String technicianEmail,
            String code,
            Pageable pageable
    );

    /**
     * Busca incidencias asignadas al técnico indicado que tienen el estado solicitado.
     *
     * @param technicianEmail correo electrónico del técnico asignado
     * @param status          estado por el que filtrar
     * @param pageable        configuración de página, tamaño y orden solicitados
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    Page<Incident> findByAssignedTechnicianEmailAndStatus(
            String technicianEmail,
            IncidentStatus status,
            Pageable pageable
    );

    /**
     * Busca las incidencias asignadas al técnico indicado con el nivel de gravedad solicitado.
     *
     * @param technicianEmail correo electrónico del técnico asignado
     * @param severity        nivel de gravedad por el que filtrar
     * @param pageable        configuración de página, tamaño y orden solicitados
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    Page<Incident> findByAssignedTechnicianEmailAndSeverity(
            String technicianEmail,
            IncidentSeverity severity,
            Pageable pageable
    );

    /**
     * Obtiene una página de incidencias comunicadas por un inspector concreto.
     *
     * @param inspectorId ID del inspector que comunicó las incidencias
     * @param pageable    configuración de página y ordenación solicitada
     * @return página de incidencias comunicadas por el inspector, que puede estar vacía
     */
    Page<Incident> findByReportedByInspectorId(Long inspectorId, Pageable pageable);

    /**
     * Obtiene una página de incidencias comunicadas por un inspector.
     *
     * @param inspectorEmail correo electrónico del inspector que comunicó las incidencias
     * @param pageable       configuración de página y ordenación solicitada
     * @return página de incidencias comunicadas por el inspector, que puede estar vacía
     */
    Page<Incident> findByReportedByInspectorEmail(String inspectorEmail, Pageable pageable);

    /**
     * Busca incidencias comunicadas por el inspector indicado cuyo código funcional contiene
     * el texto de búsqueda, sin distinguir entre mayúsculas y minúsculas.
     *
     * @param inspectorEmail correo electrónico del inspector que comunicó las incidencias
     * @param code           texto que debe contener el código funcional
     * @param pageable       configuración de página, tamaño y orden solicitados
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    Page<Incident> findByReportedByInspectorEmailAndIncidentCodeContainingIgnoreCase(
            String inspectorEmail,
            String code,
            Pageable pageable
    );

    /**
     * Busca incidencias comunicadas por el inspector indicado que tienen el estado solicitado.
     *
     * @param inspectorEmail correo electrónico del inspector que comunicó las incidencias
     * @param status         estado por el que filtrar
     * @param pageable       configuración de página, tamaño y orden solicitados
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    Page<Incident> findByReportedByInspectorEmailAndStatus(
            String inspectorEmail,
            IncidentStatus status,
            Pageable pageable
    );

    /**
     * Busca las incidencias que comunicó el inspector indicado con el nivel de gravedad solicitado,
     * incluidas las transferidas a otro responsable.
     *
     * @param inspectorEmail correo electrónico del inspector que comunicó las incidencias
     * @param severity       nivel de gravedad por el que filtrar
     * @param pageable       configuración de página, tamaño y orden solicitados
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    Page<Incident> findByReportedByInspectorEmailAndSeverity(
            String inspectorEmail,
            IncidentSeverity severity,
            Pageable pageable
    );

    /**
     * Busca las incidencias cuyo inspector responsable vigente tiene el correo indicado.
     *
     * @param responsibleInspectorEmail correo electrónico del inspector responsable
     * @param pageable                  configuración de página y ordenación solicitada
     * @return página de incidencias a cargo del inspector, que puede estar vacía
     */
    Page<Incident> findByResponsibleInspectorEmail(String responsibleInspectorEmail, Pageable pageable);

    /**
     * Busca incidencias a cargo del inspector indicado cuyo código funcional contiene
     * el texto de búsqueda, sin distinguir entre mayúsculas y minúsculas.
     *
     * @param inspectorEmail correo electrónico del inspector responsable
     * @param code           texto que debe contener el código funcional
     * @param pageable       configuración de página, tamaño y orden solicitados
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    Page<Incident> findByResponsibleInspectorEmailAndIncidentCodeContainingIgnoreCase(
            String inspectorEmail,
            String code,
            Pageable pageable
    );

    /**
     * Busca las incidencias del inspector responsable vigente con el estado indicado.
     *
     * @param responsibleInspectorEmail correo electrónico del inspector responsable
     * @param status                    estado por el que filtrar
     * @param pageable                  configuración de página y ordenación solicitada
     * @return página de incidencias que cumplen ambos criterios, que puede estar vacía
     */
    Page<Incident> findByResponsibleInspectorEmailAndStatus(
            String responsibleInspectorEmail,
            IncidentStatus status,
            Pageable pageable
    );

    /**
     * Busca las incidencias a cargo del inspector responsable vigente con el nivel de gravedad solicitado.
     *
     * @param responsibleInspectorEmail correo electrónico del inspector responsable vigente
     * @param severity                  nivel de gravedad por el que filtrar
     * @param pageable                  configuración de página, tamaño y orden solicitados
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    Page<Incident> findByResponsibleInspectorEmailAndSeverity(
            String responsibleInspectorEmail,
            IncidentSeverity severity,
            Pageable pageable
    );

    /**
     * Cuenta las incidencias con el estado indicado.
     *
     * @param status estado con el que filtrar
     * @return número de incidencias con ese estado
     */
    long countByStatus(IncidentStatus status);

    /**
     * Cuenta las incidencias sin técnico asignado cuyo estado es distinto del indicado.
     *
     * @param status estado que se excluye
     * @return número de incidencias que cumplen ambos criterios
     */
    long countByAssignedTechnicianIsNullAndStatusNot(IncidentStatus status);

    /**
     * Cuenta las incidencias con alguna de las gravedades indicadas y cuyo estado es distinto del indicado.
     *
     * @param severities gravedades que se incluyen en el recuento
     * @param status     estado que se excluye
     * @return número de incidencias que cumplen ambos criterios
     */
    long countBySeverityInAndStatusNot(Collection<IncidentSeverity> severities, IncidentStatus status);

    /**
     * Cuenta las incidencias asignadas al técnico con el estado indicado.
     *
     * @param email  correo electrónico del técnico asignado
     * @param status estado con el que filtrar
     * @return número de incidencias que cumplen ambos criterios
     */
    long countByAssignedTechnicianEmailAndStatus(String email, IncidentStatus status);

    /**
     * Cuenta las incidencias asignadas al técnico y con el estado indicado que siguen sin trabajo registrado tras el rechazo.
     *
     * @param email  correo electrónico del técnico asignado
     * @param status estado con el que filtrar
     * @return número de incidencias con un rechazo vigente y sin una actuación de trabajo posterior
     */
    @Query("\n"
            + "select count(incident.id)\n"
            + "from Incident incident\n"
            + "where incident.assignedTechnician.email = :email\n"
            + "  and incident.status = :status\n"
            + "  and incident.resolutionRejectedAt is not null\n"
            + "  and not exists (\n"
            + "      select 1\n"
            + "      from IncidentAction incidentAction\n"
            + "      where incidentAction.incident = incident\n"
            + "        and incidentAction.type = eus.birtlh.g3.incident.IncidentActionType.WORK_PERFORMED\n"
            + "        and incidentAction.createdAt > incident.resolutionRejectedAt\n"
            + "  )\n")
    long countIncidentsAwaitingActionAfterRejection(
            @Param("email") String email,
            @Param("status") IncidentStatus status
    );

    /**
     * Cuenta las incidencias a cargo del inspector responsable con el estado indicado.
     *
     * @param email  correo electrónico del inspector responsable actual
     * @param status estado con el que filtrar
     * @return número de incidencias que cumplen ambos criterios
     */
    long countByResponsibleInspectorEmailAndStatus(String email, IncidentStatus status);

    /**
     * Cuenta las incidencias según la fecha en que se comunicaron.
     *
     * @param fromInclusive inicio del periodo, incluido
     * @param toExclusive   fin del periodo, excluido
     * @return número de incidencias comunicadas en el periodo
     */
    long countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(Instant fromInclusive, Instant toExclusive);

    /**
     * Cuenta las incidencias según la fecha en que se cerraron.
     *
     * @param fromInclusive inicio del periodo, incluido
     * @param toExclusive   fin del periodo, excluido
     * @return número de incidencias cerradas en el periodo
     */
    long countByClosedAtGreaterThanEqualAndClosedAtLessThan(Instant fromInclusive, Instant toExclusive);

    /**
     * Busca las fechas de comunicación y cierre de las incidencias cerradas en el periodo indicado.
     *
     * @param fromInclusive inicio del periodo, incluido
     * @param toExclusive   fin del periodo, excluido
     * @return una fila por incidencia cerrada en el periodo
     */
    List<IncidentClosureTimeRow> findByClosedAtGreaterThanEqualAndClosedAtLessThan(
            Instant fromInclusive,
            Instant toExclusive
    );

    /**
     * Cuenta las incidencias comunicadas en el periodo para todas las máquinas del inventario.
     *
     * @param fromInclusive inicio del periodo, incluido
     * @param toExclusive   fin del periodo, excluido
     * @return una fila por máquina, ordenada por recuento descendente y por ID ascendente en caso de empate
     */
    @Query("\n"
            + "select machine.id as machineId,\n"
            + "       machine.assetCode as assetCode,\n"
            + "       machine.name as machineName,\n"
            + "       machine.location as location,\n"
            + "       count(incident.id) as incidentCount\n"
            + "from Machine machine\n"
            + "left join PreventivePlanAssignment assignment on assignment.machine = machine\n"
            + "left join Preventive preventive on preventive.preventivePlanAssignment = assignment\n"
            + "left join Incident incident on incident.preventive = preventive\n"
            + "    and incident.createdAt >= :fromInclusive and incident.createdAt < :toExclusive\n"
            + "group by machine.id, machine.assetCode, machine.name, machine.location\n"
            + "order by count(incident.id) desc, machine.id asc\n")
    List<MachineIncidentCount> findMachinesByReportedIncidentCount(
            @Param("fromInclusive") Instant fromInclusive,
            @Param("toExclusive") Instant toExclusive
    );

    /**
     * Cuenta por técnico las incidencias asignadas sin iniciar y en curso.
     *
     * @param assigned   estado de las incidencias asignadas sin iniciar
     * @param inProgress estado de las incidencias en curso
     * @return una fila por técnico con incidencias en alguno de los dos estados, ordenada por ID de técnico
     */
    @Query("\n"
            + "select technician.id as technicianId,\n"
            + "       technician.name as name,\n"
            + "       technician.lastName as lastName,\n"
            + "       sum(case when incident.status = :assigned then 1 else 0 end) as assignedCount,\n"
            + "       sum(case when incident.status = :inProgress then 1 else 0 end) as inProgressCount\n"
            + "from Incident incident\n"
            + "join incident.assignedTechnician technician\n"
            + "where incident.status in (:assigned, :inProgress)\n"
            + "group by technician.id, technician.name, technician.lastName\n"
            + "order by technician.id\n")
    List<TechnicianIncidentWorkload> findTechnicianIncidentWorkload(
            @Param("assigned") IncidentStatus assigned,
            @Param("inProgress") IncidentStatus inProgress
    );

    /**
     * Busca una incidencia por su ID y carga el preventivo de origen y su máquina.
     *
     * @param id ID de la incidencia
     * @return incidencia encontrada o un {@link Optional} vacío
     */
    @EntityGraph(attributePaths = "preventive.preventivePlanAssignment.machine")
    Optional<Incident> findForAssignmentNotificationById(Long id);

    /**
     * Contiene las fechas de comunicación y cierre de una incidencia cerrada.
     */
    interface IncidentClosureTimeRow {
        Instant getCreatedAt();

        Instant getClosedAt();
    }

    /**
     * Contiene los datos de la máquina y su recuento de incidencias comunicadas, que puede ser cero.
     */
    interface MachineIncidentCount {
        Long getMachineId();

        String getAssetCode();

        String getMachineName();

        String getLocation();

        long getIncidentCount();
    }

    /**
     * Identifica al técnico asignado y contiene sus recuentos de incidencias en ambos estados.
     */
    interface TechnicianIncidentWorkload {
        Long getTechnicianId();

        String getName();

        String getLastName();

        long getAssignedCount();

        long getInProgressCount();
    }
}
