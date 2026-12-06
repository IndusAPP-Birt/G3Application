package eus.birtlh.g3.preventive;

import eus.birtlh.g3.preventive.repository.PreventivePlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Genera códigos funcionales para planes preventivos con el prefijo {@code PLN} y siete dígitos.
 */
@Component
@RequiredArgsConstructor
public class PreventivePlanCodeGenerator {

    private static final String PREFIX = "PLN";
    private static final int NUMBER_BOUND = 10_000_000;

    private final PreventivePlanRepository preventivePlanRepository;

    /**
     * Genera un código aleatorio y repite la búsqueda si ya está asignado a un plan persistido.
     *
     * @return código disponible en el momento de la comprobación, por ejemplo {@code PLN0000001}
     */
    public String generatePreventivePlanCode() {
        String preventivePlanCode;

        do {
            int number = ThreadLocalRandom.current().nextInt(NUMBER_BOUND);
            preventivePlanCode = PREFIX + "%07d".formatted(number);
        } while (preventivePlanRepository.existsByPreventivePlanCode(preventivePlanCode));

        return preventivePlanCode;
    }
}
