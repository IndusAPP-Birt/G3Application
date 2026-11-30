package eus.birtlh.g3.incident.repository;

import eus.birtlh.g3.incident.IncidentAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio de persistencia para las actuaciones registradas en incidencias.
 */
public interface IncidentActionRepository extends JpaRepository<IncidentAction, Long> {

    /**
     * Comprueba si una incidencia tiene al menos una actuación de trabajo registrada.
     *
     * @param incidentId identificador de la incidencia consultada
     * @return {@code true} si existe alguna actuación asociada; {@code false} en caso contrario
     */
    boolean existsByIncidentId(Long incidentId);

    /**
     * Obtiene las actuaciones registradas en una incidencia en orden cronológico ascendente.
     *
     * @param incidentId identificador de la incidencia consultada
     * @return actuaciones asociadas a la incidencia, de la más antigua a la más reciente
     */
    List<IncidentAction> findByIncidentIdOrderByCreatedAtAsc(Long incidentId);
}
