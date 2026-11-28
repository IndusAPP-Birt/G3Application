package eus.birtlh.g3.incident.repository;

import eus.birtlh.g3.incident.IncidentAction;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de persistencia para las actuaciones registradas en incidencias.
 */
public interface IncidentActionRepository extends JpaRepository<IncidentAction, Long> {
}
