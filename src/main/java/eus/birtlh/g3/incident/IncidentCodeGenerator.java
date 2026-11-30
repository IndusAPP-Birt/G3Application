package eus.birtlh.g3.incident;

import eus.birtlh.g3.incident.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Genera códigos de negocio para las incidencias.
 *
 * <p>Los códigos constan del prefijo {@code INC} y siete dígitos. Antes de devolver cada código,
 * comprueba que no esté ya asignado a una incidencia persistida.</p>
 */
@Component
@RequiredArgsConstructor
public class IncidentCodeGenerator {

    private static final String PREFIX = "INC";
    private static final int NUMBER_BOUND = 10_000_000;

    private final IncidentRepository incidentRepository;

    /**
     * Genera un código de incidencia que no está asignado en el momento de su comprobación.
     *
     * @return código de negocio de la incidencia con el formato {@code INC0000000}
     */
    public String generateIncidentCode() {
        String incidentCode;

        do {
            int number = ThreadLocalRandom.current().nextInt(NUMBER_BOUND);
            incidentCode = PREFIX + "%07d".formatted(number);
        } while (incidentRepository.existsByIncidentCode(incidentCode));

        return incidentCode;
    }
}
