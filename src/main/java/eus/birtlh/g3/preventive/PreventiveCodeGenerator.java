package eus.birtlh.g3.preventive;

import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Genera códigos funcionales para ejecuciones preventivas con el prefijo {@code PRV} y siete dígitos.
 */
@Component
@RequiredArgsConstructor
public class PreventiveCodeGenerator {

    private static final String PREFIX = "PRV";
    private static final int NUMBER_BOUND = 10_000_000;

    private final PreventiveRepository preventiveRepository;

    /**
     * Genera un código aleatorio y elige otro si ya lo utiliza un preventivo persistido.
     *
     * @return código disponible en el momento de la comprobación, por ejemplo {@code PRV0000001}
     */
    public String generatePreventiveCode() {
        String preventiveCode;

        do {
            int number = ThreadLocalRandom.current().nextInt(NUMBER_BOUND);
            preventiveCode = PREFIX + "%07d".formatted(number);
        } while (preventiveRepository.existsByPreventiveCode(preventiveCode));

        return preventiveCode;
    }
}
