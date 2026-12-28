package eus.birtlh.g3.preventive.repository;

import eus.birtlh.g3.preventive.PreventivePlanAssignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Gestiona la persistencia y las consultas de asignaciones de planes preventivos.
 */
public interface PreventivePlanAssignmentRepository extends JpaRepository<PreventivePlanAssignment, Long> {

    /**
     * Comprueba si una asignación ya utiliza el código funcional indicado.
     *
     * @param preventivePlanAssignmentCode código funcional candidato
     * @return {@code true} si existe una asignación con ese código
     */
    boolean existsByPreventivePlanAssignmentCode(String preventivePlanAssignmentCode);

    // TODO: Revisar la carga del plan y la máquina en los listados paginados
    //  para evitar consultas adicionales al convertir las asignaciones en respuestas.

    /**
     * Busca asignaciones preventivas cuyo código funcional contiene el texto indicado,
     * sin distinguir entre mayúsculas y minúsculas.
     *
     * @param preventivePlanAssignmentCode texto que debe contener el código funcional
     * @param pageable                     configuración de página, tamaño y orden solicitados
     * @return página de asignaciones preventivas coincidentes, que puede estar vacía
     */
    Page<PreventivePlanAssignment> findByPreventivePlanAssignmentCodeContainingIgnoreCase(
            String preventivePlanAssignmentCode,
            Pageable pageable
    );

    /**
     * Busca las asignaciones preventivas según su estado de activación y carga el plan y la máquina vinculados.
     *
     * @param active   {@code true} para las asignaciones activas; {@code false} para las inactivas
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de asignaciones con el estado solicitado, que puede estar vacía
     */
    @EntityGraph(attributePaths = {"preventivePlan", "machine"})
    Page<PreventivePlanAssignment> findByActive(Boolean active, Pageable pageable);

    /**
     * Busca las asignaciones preventivas configuradas para una máquina.
     *
     * @param machineId ID de la máquina con la que filtrar
     * @param pageable  configuración de página, tamaño y orden solicitados
     * @return página de asignaciones de la máquina, que puede estar vacía
     */
    Page<PreventivePlanAssignment> findByMachineId(Long machineId, Pageable pageable);

    /**
     * Busca las asignaciones configuradas a partir de una plantilla preventiva.
     *
     * @param preventivePlanId ID de la plantilla con la que filtrar
     * @param pageable         configuración de página, tamaño y orden solicitados
     * @return página de asignaciones de la plantilla, que puede estar vacía
     */
    Page<PreventivePlanAssignment> findByPreventivePlanId(Long preventivePlanId, Pageable pageable);

    /**
     * Comprueba si ya existe una asignación para la pareja formada por una plantilla y una
     * máquina.
     *
     * @param preventivePlanId ID de la plantilla preventiva
     * @param machineId        ID de la máquina
     * @return {@code true} si la pareja ya tiene una asignación; {@code false} en caso contrario
     */
    boolean existsByPreventivePlanIdAndMachineId(Long preventivePlanId, Long machineId);
}
