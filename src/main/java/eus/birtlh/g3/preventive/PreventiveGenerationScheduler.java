package eus.birtlh.g3.preventive;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Programa la generación de preventivos según el cron y la zona horaria configurados.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PreventiveGenerationScheduler {

    private final PreventiveGenerationService preventiveGenerationService;

    @Value("${preventive.generation.zone}")
    private String generationZone;

    /**
     * Genera los preventivos que han entrado en su ventana de aviso según la fecha de la zona
     * configurada.
     */
    @Scheduled(
            cron = "${preventive.generation.cron}",
            zone = "${preventive.generation.zone}"
    )
    public void generatePendingPreventives() {
        int generatedPreventives =
                preventiveGenerationService.generatePendingPreventives(
                        LocalDate.now(ZoneId.of(generationZone))
                );

        log.info("Se han generado {} preventivos.", generatedPreventives);
    }
}
