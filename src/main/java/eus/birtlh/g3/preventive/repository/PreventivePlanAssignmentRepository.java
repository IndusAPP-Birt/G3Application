package eus.birtlh.g3.preventive.repository;

import eus.birtlh.g3.preventive.PreventivePlanAssignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio de persistencia para las asignaciones de plantillas preventivas a máquinas.
 *
 * <p>Incluye consultas por código funcional, estado de activación, plantilla y máquina.</p>
 */
public interface PreventivePlanAssignmentRepository extends JpaRepository<PreventivePlanAssignment, Long> {

    /**
     * Comprueba si una asignación ya utiliza el código funcional indicado.
     *
     * @param preventivePlanAssignmentCode código funcional candidato
     * @return {@code true} si existe una asignación con ese código
     */
    boolean existsByPreventivePlanAssignmentCode(String preventivePlanAssignmentCode);

    /**
     * Busca una asignación por coincidencia exacta de su código funcional.
     *
     * @param preventivePlanAssignmentCode código funcional normalizado a mayúsculas
     * @return asignación encontrada o un {@link Optional} vacío
     */
    Optional<PreventivePlanAssignment> findByPreventivePlanAssignmentCode(String preventivePlanAssignmentCode);

    /**
     * Busca las asignaciones preventivas según su estado de activación.
     *
     * @param active {@code true} para las asignaciones activas; {@code false} para las inactivas
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de asignaciones con el estado solicitado; puede no contener resultados
     */
    Page<PreventivePlanAssignment> findByActive(Boolean active, Pageable pageable);

    /**
     * Busca las asignaciones preventivas configuradas para una máquina.
     *
     * @param machineId identificador de la máquina con la que filtrar
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de asignaciones de la máquina; puede no contener resultados
     */
    Page<PreventivePlanAssignment> findByMachineId(Long machineId, Pageable pageable);

    /**
     * Busca las asignaciones configuradas a partir de una plantilla preventiva.
     *
     * @param preventivePlanId identificador de la plantilla con la que filtrar
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de asignaciones de la plantilla; puede no contener resultados
     */
    Page<PreventivePlanAssignment> findByPreventivePlanId(Long preventivePlanId, Pageable pageable);

    /**
     * Comprueba si ya existe una asignación para la pareja formada por una plantilla y una
     * máquina.
     *
     * @param preventivePlanId identificador de la plantilla preventiva
     * @param machineId identificador de la máquina
     * @return {@code true} si la pareja ya tiene una asignación; {@code false} en caso contrario
     */
    boolean existsByPreventivePlanIdAndMachineId(Long preventivePlanId, Long machineId);
}
