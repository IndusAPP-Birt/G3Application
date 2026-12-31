package eus.birtlh.g3.preventive.repository;

import eus.birtlh.g3.preventive.Preventive;
import eus.birtlh.g3.preventive.PreventiveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Gestiona la persistencia y las consultas de preventivos.
 */
public interface PreventiveRepository extends JpaRepository<Preventive, Long> {

    /**
     * Comprueba si un preventivo ya tiene asignado el código funcional indicado.
     *
     * @param preventiveCode código funcional candidato
     * @return {@code true} si existe un preventivo con ese código
     */
    boolean existsByPreventiveCode(String preventiveCode);

    // TODO: Revisar la carga de las relaciones usadas por PreventiveMapper en los listados paginados
    //  para evitar consultas adicionales por preventivo.

    /**
     * Busca preventivos cuyo código funcional contiene el texto indicado, sin distinguir entre
     * mayúsculas y minúsculas.
     *
     * @param code     texto que debe contener el código funcional
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de preventivos coincidentes, que puede estar vacía
     */
    Page<Preventive> findByPreventiveCodeContainingIgnoreCase(String code, Pageable pageable);

    /**
     * Busca los preventivos generados desde asignaciones de una plantilla preventiva.
     *
     * @param preventivePlanId ID de la plantilla con la que filtrar
     * @param pageable         configuración de página, tamaño y orden solicitados
     * @return página de preventivos de la plantilla, que puede estar vacía
     */
    Page<Preventive> findByPreventivePlanAssignmentPreventivePlanId(
            Long preventivePlanId,
            Pageable pageable
    );

    /**
     * Busca los preventivos generados desde asignaciones configuradas para una máquina.
     *
     * @param machineId ID de la máquina con la que filtrar
     * @param pageable  configuración de página, tamaño y orden solicitados
     * @return página de preventivos de la máquina, que puede estar vacía
     */
    Page<Preventive> findByPreventivePlanAssignmentMachineId(
            Long machineId,
            Pageable pageable
    );

    /**
     * Busca los preventivos según su estado.
     *
     * @param status   estado con el que filtrar
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de preventivos con el estado indicado, que puede estar vacía
     */
    Page<Preventive> findByStatus(PreventiveStatus status, Pageable pageable);

    /**
     * Busca los preventivos asignados a un inspector.
     *
     * @param inspectorId ID del inspector con el que filtrar
     * @param pageable    configuración de página, tamaño y orden solicitados
     * @return página de preventivos asignados al inspector, que puede estar vacía
     */
    Page<Preventive> findByAssignedInspectorId(Long inspectorId, Pageable pageable);

    /**
     * Busca los preventivos cuya fecha prevista está comprendida en un rango inclusivo.
     *
     * @param from     fecha inicial del rango, incluida
     * @param to       fecha final del rango, incluida
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de preventivos previstos en el rango, que puede estar vacía
     */
    Page<Preventive> findByDueDateBetween(
            LocalDate from,
            LocalDate to,
            Pageable pageable
    );

    /**
     * Busca los preventivos asignados al inspector identificado por su correo electrónico.
     *
     * @param email    correo electrónico del inspector con el que filtrar
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de preventivos asignados al inspector, que puede estar vacía
     */
    Page<Preventive> findByAssignedInspectorEmail(String email, Pageable pageable);

    /**
     * Busca preventivos asignados al inspector indicado cuyo código funcional contiene el texto recibido,
     * sin distinguir entre mayúsculas y minúsculas.
     *
     * @param inspectorEmail correo electrónico del inspector asignado
     * @param code           texto que debe contener el código funcional
     * @param pageable       configuración de página, tamaño y orden solicitados
     * @return página de preventivos coincidentes, que puede estar vacía
     */
    Page<Preventive> findByAssignedInspectorEmailAndPreventiveCodeContainingIgnoreCase(
            String inspectorEmail,
            String code,
            Pageable pageable
    );

    /**
     * Busca preventivos asignados al inspector indicado que tienen el estado solicitado.
     *
     * @param inspectorEmail correo electrónico del inspector asignado
     * @param status         estado por el que filtrar
     * @param pageable       configuración de página, tamaño y orden solicitados
     * @return página de preventivos coincidentes, que puede estar vacía
     */
    Page<Preventive> findByAssignedInspectorEmailAndStatus(
            String inspectorEmail,
            PreventiveStatus status,
            Pageable pageable
    );

    /**
     * Busca los preventivos cuya asignación fue realizada por un administrador identificado por
     * su correo electrónico.
     *
     * @param email    correo electrónico del administrador con el que filtrar
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de preventivos asignados por el administrador, que puede estar vacía
     */
    Page<Preventive> findByAssignedByAdministratorEmail(String email, Pageable pageable);

    /**
     * Busca un preventivo por su ID y solicita la carga de la máquina y del administrador
     * que realizó la asignación vigente, si existe.
     *
     * @param id ID del preventivo
     * @return preventivo encontrado o un {@link Optional} vacío
     */
    @EntityGraph(
            attributePaths = {
                    "assignedByAdministrator",
                    "preventivePlanAssignment.machine"
            }
    )
    Optional<Preventive> findForAssignmentNotificationById(Long id);

    /**
     * Cuenta los preventivos con el estado indicado.
     *
     * @param status estado con el que filtrar
     * @return número de preventivos con ese estado
     */
    long countByStatus(PreventiveStatus status);

    /**
     * Cuenta los preventivos con vencimiento anterior a la fecha indicada
     * y cuyo estado es distinto del indicado.
     *
     * @param dueDate fecha de corte, excluida del recuento
     * @param status  estado que se excluye
     * @return número de preventivos que cumplen ambos criterios
     */
    long countByDueDateBeforeAndStatusNot(LocalDate dueDate, PreventiveStatus status);

    /**
     * Cuenta los preventivos según la fecha en que se completaron.
     *
     * @param fromInclusive inicio del periodo, incluido
     * @param toExclusive   fin del periodo, excluido
     * @return número de preventivos completados en el periodo
     */
    long countByCompletedAtGreaterThanEqualAndCompletedAtLessThan(
            Instant fromInclusive,
            Instant toExclusive
    );

    /**
     * Cuenta los preventivos según la fecha en que se generaron.
     *
     * @param fromInclusive inicio del periodo, incluido
     * @param toExclusive   fin del periodo, excluido
     * @return número de preventivos generados en el periodo
     */
    long countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(
            Instant fromInclusive,
            Instant toExclusive
    );

    /**
     * Cuenta los preventivos asignados al inspector con el estado indicado.
     *
     * @param email  correo electrónico del inspector asignado
     * @param status estado con el que filtrar
     * @return número de preventivos que cumplen ambos criterios
     */
    long countByAssignedInspectorEmailAndStatus(String email, PreventiveStatus status);

    /**
     * Cuenta los preventivos asignados al inspector que vencieron antes de la fecha de corte
     * y cuyo estado es distinto del indicado.
     *
     * @param email   correo electrónico del inspector asignado
     * @param dueDate fecha de corte, excluida del recuento
     * @param status  estado que se excluye
     * @return número de preventivos que cumplen los tres criterios
     */
    long countByAssignedInspectorEmailAndDueDateBeforeAndStatusNot(
            String email,
            LocalDate dueDate,
            PreventiveStatus status
    );

    /**
     * Obtiene las fechas de vencimiento y finalización de los preventivos del periodo que cumplen los filtros indicados.
     *
     * @param fromInclusive    fecha inicial del periodo, incluida
     * @param toExclusive      fecha final del periodo, excluida
     * @param machineId        ID de la máquina o {@code null} para consultar todas
     * @param preventivePlanId ID del plan preventivo o {@code null} para consultar todos
     * @return una fila por preventivo con vencimiento en el periodo y que coincide con los filtros
     */
    @Query("\n"
            + "select preventive.dueDate as dueDate,\n"
            + "       preventive.completedAt as completedAt\n"
            + "from Preventive preventive\n"
            + "join preventive.preventivePlanAssignment assignment\n"
            + "where preventive.dueDate >= :fromInclusive\n"
            + "  and preventive.dueDate < :toExclusive\n"
            + "  and (:machineId is null or assignment.machine.id = :machineId)\n"
            + "  and (:preventivePlanId is null or assignment.preventivePlan.id = :preventivePlanId)\n")
    List<PreventiveComplianceRow> findForMonthlyCompliance(
            @Param("fromInclusive") LocalDate fromInclusive,
            @Param("toExclusive") LocalDate toExclusive,
            @Param("machineId") Long machineId,
            @Param("preventivePlanId") Long preventivePlanId
    );

    /**
     * Cuenta por inspector los preventivos asignados sin iniciar y en curso.
     *
     * @param assigned   estado de los preventivos asignados sin iniciar
     * @param inProgress estado de los preventivos en curso
     * @return una fila por inspector con preventivos en alguno de los dos estados, ordenada por ID de inspector
     */
    @Query("\n"
            + "select inspector.id as inspectorId,\n"
            + "       inspector.name as name,\n"
            + "       inspector.lastName as lastName,\n"
            + "       sum(case when preventive.status = :assigned then 1 else 0 end) as assignedCount,\n"
            + "       sum(case when preventive.status = :inProgress then 1 else 0 end) as inProgressCount\n"
            + "from Preventive preventive\n"
            + "join preventive.assignedInspector inspector\n"
            + "where preventive.status in (:assigned, :inProgress)\n"
            + "group by inspector.id, inspector.name, inspector.lastName\n"
            + "order by inspector.id\n")
    List<InspectorPreventiveWorkload> findInspectorPreventiveWorkload(
            @Param("assigned") PreventiveStatus assigned,
            @Param("inProgress") PreventiveStatus inProgress
    );

    /**
     * Identifica al inspector asignado y contiene sus recuentos de preventivos en ambos estados.
     */
    interface InspectorPreventiveWorkload {
        Long getInspectorId();
        String getName();
        String getLastName();
        long getAssignedCount();
        long getInProgressCount();
    }

    /**
     * Contiene la fecha de vencimiento y, si el preventivo se completó, la fecha de finalización.
     */
    interface PreventiveComplianceRow {
        LocalDate getDueDate();
        Instant getCompletedAt();
    }
}
