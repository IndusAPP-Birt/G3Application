package eus.birtlh.g3.preventive;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Programa la generación de preventivos según el cron y la zona horaria configurados.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PreventiveGenerationScheduler {

    private final PreventiveGenerationService preventiveGenerationService;

    /**
     * Ejecuta la generación de preventivos elegibles según el cron y la zona horaria configurados.
     */
    @Scheduled(
            cron = "${preventive.generation.cron}",
            zone = "${preventive.generation.zone}"
    )
    public void generatePendingPreventives() {
        int generatedPreventives = preventiveGenerationService.generatePendingPreventives();
        log.info("Se han generado {} preventivos.", generatedPreventives);
    }
}
