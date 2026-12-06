package eus.birtlh.g3.preventive;

import eus.birtlh.g3.preventive.repository.PreventivePlanAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Genera códigos funcionales para las asignaciones de planes preventivos a máquinas.
 * Cada código consta del prefijo {@code PPA} y siete dígitos.
 */
@Component
@RequiredArgsConstructor
public class PreventivePlanAssignmentCodeGenerator {

    private static final String PREFIX = "PPA";
    private static final int NUMBER_BOUND = 10_000_000;

    private final PreventivePlanAssignmentRepository preventivePlanAssignmentRepository;

    /**
     * Genera un código aleatorio y elige otro si ya lo utiliza una asignación persistida.
     *
     * @return código disponible en el momento de la comprobación, por ejemplo {@code PPA0000001}
     */
    public String generatePreventivePlanAssignmentCode() {
        String preventivePlanAssignmentCode;

        do {
            int number = ThreadLocalRandom.current().nextInt(NUMBER_BOUND);
            preventivePlanAssignmentCode = PREFIX + "%07d".formatted(number);
        } while (preventivePlanAssignmentRepository.existsByPreventivePlanAssignmentCode(preventivePlanAssignmentCode));

        return preventivePlanAssignmentCode;
    }
}
