package eus.birtlh.g3.preventive.repository;

import eus.birtlh.g3.preventive.PreventivePlan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Gestiona la persistencia y las consultas de planes preventivos.
 */
public interface PreventivePlanRepository extends JpaRepository<PreventivePlan, Long> {

    /**
     * Comprueba si una plantilla ya utiliza el código funcional indicado.
     *
     * @param preventivePlanCode código funcional candidato
     * @return {@code true} si existe una plantilla con ese código
     */
    boolean existsByPreventivePlanCode(String preventivePlanCode);

    /**
     * Busca planes preventivos cuyo código funcional contiene el texto indicado, sin distinguir entre
     * mayúsculas y minúsculas.
     *
     * @param preventivePlanCode texto que debe contener el código funcional
     * @param pageable           configuración de página, tamaño y orden solicitados
     * @return página de planes preventivos coincidentes, que puede estar vacía
     */
    Page<PreventivePlan> findByPreventivePlanCodeContainingIgnoreCase(
            String preventivePlanCode,
            Pageable pageable
    );

    /**
     * Busca plantillas preventivas según su disponibilidad para nuevas asignaciones.
     *
     * @param active   {@code true} para las plantillas activas; {@code false} para las inactivas
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de plantillas con el estado solicitado, que puede estar vacía
     */
    Page<PreventivePlan> findByActive(Boolean active, Pageable pageable);

    /**
     * Busca plantillas preventivas cuyo nombre contiene el texto indicado, sin distinguir entre
     * mayúsculas y minúsculas.
     *
     * @param name     texto parcial del nombre con el que filtrar
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de plantillas coincidentes, que puede estar vacía
     */
    Page<PreventivePlan> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
