package eus.birtlh.g3.incident.repository;

import eus.birtlh.g3.incident.IncidentAction;
import eus.birtlh.g3.incident.IncidentActionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de actuaciones de trabajo y rechazos de resolución de incidencias.
 */
public interface IncidentActionRepository extends JpaRepository<IncidentAction, Long> {

    // TODO: Valorar la carga de recordedBy junto con las entradas en las búsquedas paginadas
    //  y en la consulta del historial para evitar consultas adicionales por cada autor distinto.

    /**
     * Obtiene el historial de trabajo y rechazos de una incidencia en orden cronológico ascendente.
     *
     * @param incidentId ID de la incidencia consultada
     * @return entradas de la incidencia, de la más antigua a la más reciente
     */
    List<IncidentAction> findByIncidentIdOrderByCreatedAtAsc(Long incidentId);

    /**
     * Busca una actuación dentro de la incidencia indicada.
     *
     * @param id         ID de la actuación
     * @param incidentId ID de la incidencia a la que debe pertenecer
     * @return actuación encontrada o un {@link Optional} vacío si no existe esa combinación
     */
    Optional<IncidentAction> findByIdAndIncidentId(Long id, Long incidentId);

    /**
     * Busca actuaciones y rechazos de cualquier incidencia por el código funcional de la entrada
     * (ACT o REJ), mediante coincidencia parcial sin distinguir entre mayúsculas y minúsculas.
     *
     * @param code     fragmento del código funcional de la entrada
     * @param pageable paginación y orden de la consulta
     * @return página de coincidencias
     */
    Page<IncidentAction> findByIncidentActionCodeContainingIgnoreCase(String code, Pageable pageable);

    /**
     * Busca actuaciones y rechazos de incidencias que el inspector comunicó o tiene a su cargo.
     * La coincidencia parcial del código funcional no distingue entre mayúsculas y minúsculas.
     *
     * @param inspectorId ID del inspector
     * @param code        texto de búsqueda del código funcional
     * @param pageable    paginación y orden de la consulta
     * @return página de coincidencias accesibles para el inspector
     */
    @Query("\n"
            + "select incidentAction\n"
            + "from IncidentAction incidentAction\n"
            + "join incidentAction.incident incident\n"
            + "where (\n"
            + "    incident.reportedByInspector.id = :inspectorId\n"
            + "    or incident.responsibleInspector.id = :inspectorId\n"
            + ")\n"
            + "and locate(lower(:code), lower(incidentAction.incidentActionCode)) > 0\n")
    Page<IncidentAction> findVisibleToInspectorByCode(
            @Param("inspectorId") Long inspectorId,
            @Param("code") String code,
            Pageable pageable
    );

    /**
     * Busca actuaciones y rechazos de incidencias asignadas al técnico.
     * La coincidencia parcial del código funcional no distingue entre mayúsculas y minúsculas.
     *
     * @param technicianId ID del técnico asignado
     * @param code         texto de búsqueda del código funcional
     * @param pageable     paginación y orden de la consulta
     * @return página de coincidencias accesibles para el técnico
     */
    Page<IncidentAction> findByIncidentAssignedTechnicianIdAndIncidentActionCodeContainingIgnoreCase(
            Long technicianId,
            String code,
            Pageable pageable
    );

    /**
     * Comprueba si una actuación ya utiliza el código funcional indicado.
     *
     * @param incidentActionCode código funcional candidato
     * @return {@code true} si existe una actuación con ese código
     */
    boolean existsByIncidentActionCode(String incidentActionCode);

    /**
     * Comprueba si la incidencia tiene una entrada del tipo indicado.
     *
     * @param incidentId ID de la incidencia
     * @param type       tipo de entrada buscado
     * @return {@code true} si existe una entrada de ese tipo en la incidencia
     */
    boolean existsByIncidentIdAndType(Long incidentId, IncidentActionType type);

    /**
     * Comprueba si la incidencia tiene una entrada del tipo indicado posterior a un instante.
     *
     * @param incidentId ID de la incidencia
     * @param type       tipo de entrada buscado
     * @param after      instante que la fecha de la entrada debe superar
     * @return {@code true} si existe una entrada que cumple los criterios
     */
    boolean existsByIncidentIdAndTypeAndCreatedAtAfter(
            Long incidentId,
            IncidentActionType type,
            Instant after
    );
}
