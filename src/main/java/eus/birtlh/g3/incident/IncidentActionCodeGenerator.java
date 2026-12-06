package eus.birtlh.g3.incident;

import eus.birtlh.g3.incident.repository.IncidentActionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Genera códigos funcionales para actuaciones de incidencias con el prefijo {@code ACT}
 * seguido de siete dígitos.
 */
@Component
@RequiredArgsConstructor
public class IncidentActionCodeGenerator {

    private static final String PREFIX = "ACT";
    private static final int NUMBER_BOUND = 10_000_000;

    private final IncidentActionRepository incidentActionRepository;

    /**
     * Genera un código aleatorio y elige otro si ya lo utiliza una actuación persistida.
     *
     * @return código disponible en el momento de la comprobación, por ejemplo {@code ACT0000001}
     */
    public String generateIncidentActionCode() {
        String incidentActionCode;

        do {
            int number = ThreadLocalRandom.current().nextInt(NUMBER_BOUND);
            incidentActionCode = PREFIX + "%07d".formatted(number);
        } while (incidentActionRepository.existsByIncidentActionCode(incidentActionCode));

        return incidentActionCode;
    }
}
