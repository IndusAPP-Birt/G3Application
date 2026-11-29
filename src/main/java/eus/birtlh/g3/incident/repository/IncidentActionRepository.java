package eus.birtlh.g3.incident.repository;

import eus.birtlh.g3.incident.IncidentAction;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
