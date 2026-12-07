package eus.birtlh.g3.preventive;

import eus.birtlh.g3.common.FunctionalCodeGenerator;
import eus.birtlh.g3.machine.MachineStatus;
import eus.birtlh.g3.preventive.repository.PreventivePlanAssignmentRepository;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Servicio que genera ejecuciones preventivas a partir de asignaciones elegibles de plantillas
 * a máquinas.
 *
 * <p>Una asignación es elegible cuando tanto ella como su plan están activos y su máquina se
 * encuentra en estado {@link MachineStatus#ACTIVE}.</p>
 */
@Service
@RequiredArgsConstructor
public class PreventiveGenerationService {

    private static final int BATCH_SIZE = 100;

    private final PreventivePlanAssignmentRepository preventivePlanAssignmentRepository;
    private final PreventiveRepository preventiveRepository;
    private final FunctionalCodeGenerator functionalCodeGenerator;

    /**
     * Genera preventivos pendientes para las asignaciones elegibles que han entrado en su ventana
     * de aviso.
     *
     * <p>Si la asignación, su plan o su máquina no cumplen las condiciones de generación, no se
     * crea un preventivo ni se modifica su próxima fecha prevista. Cuando procede la generación,
     * asigna un código funcional a la nueva ejecución y, tras guardarla, avanza la fecha según
     * el intervalo configurado.</p>
     *
     * @param today fecha de referencia para evaluar la planificación
     * @return número de preventivos generados
     */
    @Transactional
    public int generatePendingPreventives(LocalDate today) {
        int generatedPreventives = 0;
        int pageNumber = 0;
        Page<PreventivePlanAssignment> preventivePlanAssignments;

        do {
            preventivePlanAssignments = preventivePlanAssignmentRepository.findByActive(
                    true,
                    PageRequest.of(pageNumber, BATCH_SIZE, Sort.by("id").ascending())
            );

            for (PreventivePlanAssignment preventivePlanAssignment : preventivePlanAssignments) {
                if (!isEligibleForGeneration(preventivePlanAssignment)) {
                    continue;
                }

                LocalDate generationDate = today.plusDays(preventivePlanAssignment.getNoticeDays());

                if (!preventivePlanAssignment.getNextDueDate().isAfter(generationDate)) {
                    String preventiveCode = functionalCodeGenerator.generate(
                            "PRV",
                            preventiveRepository::existsByPreventiveCode
                    );

                    preventiveRepository.save(
                            new Preventive(
                                    preventiveCode,
                                    preventivePlanAssignment,
                                    preventivePlanAssignment.getNextDueDate()
                            )
                    );

                    preventivePlanAssignment.advanceNextDueDate();
                    generatedPreventives++;
                }
            }

            pageNumber++;
        } while (preventivePlanAssignments.hasNext());

        return generatedPreventives;
    }

    /**
     * Comprueba las condiciones no temporales necesarias para generar un preventivo.
     *
     * @param preventivePlanAssignment asignación que se desea evaluar
     * @return {@code true} si la asignación, su plan y su máquina permiten la generación
     */
    private boolean isEligibleForGeneration(
            PreventivePlanAssignment preventivePlanAssignment
    ) {
        return preventivePlanAssignment.isActive()
                && preventivePlanAssignment.getPreventivePlan().isActive()
                && preventivePlanAssignment.getMachine().getStatus() == MachineStatus.ACTIVE;
    }
}
