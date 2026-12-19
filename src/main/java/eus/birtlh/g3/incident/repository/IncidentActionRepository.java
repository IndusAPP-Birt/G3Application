package eus.birtlh.g3.incident.repository;

import eus.birtlh.g3.incident.IncidentAction;
import eus.birtlh.g3.incident.IncidentActionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de actuaciones de trabajo y rechazos de resolución de incidencias.
 */
public interface IncidentActionRepository extends JpaRepository<IncidentAction, Long> {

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

    /**
     * Comprueba si una actuación ya utiliza el código funcional indicado.
     *
     * @param incidentActionCode código funcional candidato
     * @return {@code true} si existe una actuación con ese código
     */
    boolean existsByIncidentActionCode(String incidentActionCode);

    /**
     * Busca una actuación por coincidencia exacta de su código funcional.
     *
     * @param incidentActionCode código funcional normalizado a mayúsculas
     * @return actuación encontrada o un {@link Optional} vacío
     */
    Optional<IncidentAction> findByIncidentActionCode(String incidentActionCode);

    /**
     * Busca una actuación dentro de la incidencia indicada.
     *
     * @param id         ID de la actuación
     * @param incidentId ID de la incidencia a la que debe pertenecer
     * @return actuación encontrada o un {@link Optional} vacío si no existe esa combinación
     */
    Optional<IncidentAction> findByIdAndIncidentId(Long id, Long incidentId);

    /**
     * Obtiene el historial de trabajo y rechazos de una incidencia en orden cronológico ascendente.
     *
     * @param incidentId ID de la incidencia consultada
     * @return entradas de la incidencia, de la más antigua a la más reciente
     */
    List<IncidentAction> findByIncidentIdOrderByCreatedAtAsc(Long incidentId);
}
