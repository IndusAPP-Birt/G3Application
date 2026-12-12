package eus.birtlh.g3.incident.repository;

import eus.birtlh.g3.incident.IncidentAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de persistencia para las actuaciones registradas en incidencias.
 */
public interface IncidentActionRepository extends JpaRepository<IncidentAction, Long> {

    /**
     * Comprueba si una incidencia tiene al menos una actuación registrada.
     *
     * @param incidentId ID de la incidencia consultada
     * @return {@code true} si existe alguna actuación asociada y {@code false} en caso contrario
     */
    boolean existsByIncidentId(Long incidentId);

    /**
     * Comprueba si la incidencia tiene una actuación registrada estrictamente después del instante indicado.
     *
     * @param incidentId ID de la incidencia
     * @param after      instante excluido a partir del cual se buscan actuaciones
     * @return {@code true} si existe una actuación posterior
     */
    boolean existsByIncidentIdAndCreatedAtAfter(Long incidentId, Instant after);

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
     * Obtiene las actuaciones registradas en una incidencia en orden cronológico ascendente.
     *
     * @param incidentId ID de la incidencia consultada
     * @return actuaciones asociadas a la incidencia, de la más antigua a la más reciente
     */
    List<IncidentAction> findByIncidentIdOrderByCreatedAtAsc(Long incidentId);
}
