package eus.birtlh.g3.preventive;

import eus.birtlh.g3.common.FunctionalCodeGenerator;
import eus.birtlh.g3.machine.MachineStatus;
import eus.birtlh.g3.preventive.repository.PreventivePlanAssignmentRepository;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Genera preventivos cuando su asignación, su plan, su máquina y su calendario lo permiten.
 */
@Service
@RequiredArgsConstructor
public class PreventiveGenerationService {

    private static final int BATCH_SIZE = 100;

    private final PreventivePlanAssignmentRepository preventivePlanAssignmentRepository;
    private final PreventiveRepository preventiveRepository;
    private final FunctionalCodeGenerator functionalCodeGenerator;

    @Value("${preventive.generation.zone}")
    private String generationZone;

    /**
     * Genera los preventivos elegibles tomando como referencia la fecha actual en la zona horaria configurada.
     *
     * @return número de preventivos generados
     */
    @Transactional
    public int generatePendingPreventives() {
        return generatePendingPreventives(LocalDate.now(ZoneId.of(generationZone)));
    }

    /**
     * Genera un preventivo pendiente por cada asignación elegible cuyo vencimiento ya puede atenderse.
     *
     * <p>El vencimiento debe ser igual o anterior a la fecha de referencia más los días de aviso.
     * La fecha de vencimiento se copia al preventivo y solo se avanza al guardar la nueva ejecución.</p>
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
     * Comprueba que la asignación y su plan estén activos y que la máquina esté en estado ACTIVE.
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
