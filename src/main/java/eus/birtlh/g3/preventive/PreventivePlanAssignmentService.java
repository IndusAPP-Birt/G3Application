package eus.birtlh.g3.preventive;

import eus.birtlh.g3.common.FunctionalCodeGenerator;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.machine.Machine;
import eus.birtlh.g3.machine.MachineStatus;
import eus.birtlh.g3.machine.exception.MachineNotActiveException;
import eus.birtlh.g3.machine.exception.MachineNotFoundException;
import eus.birtlh.g3.machine.repository.MachineRepository;
import eus.birtlh.g3.preventive.dto.assignment.CreatePreventivePlanAssignmentRequest;
import eus.birtlh.g3.preventive.dto.assignment.UpdatePreventivePlanAssignmentRequest;
import eus.birtlh.g3.preventive.dto.assignment.PreventivePlanAssignmentResponse;
import eus.birtlh.g3.preventive.exception.assignment.PreventivePlanAssignmentAlreadyExistsException;
import eus.birtlh.g3.preventive.exception.assignment.PreventivePlanAssignmentNotFoundException;
import eus.birtlh.g3.preventive.exception.plan.PreventivePlanInactiveException;
import eus.birtlh.g3.preventive.exception.plan.PreventivePlanNotFoundException;
import eus.birtlh.g3.preventive.mapper.PreventivePlanAssignmentMapper;
import eus.birtlh.g3.preventive.repository.PreventivePlanAssignmentRepository;
import eus.birtlh.g3.preventive.repository.PreventivePlanRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestiona las asignaciones de planes preventivos a máquinas y sus calendarios.
 */
@Service
@RequiredArgsConstructor
public class PreventivePlanAssignmentService {

    private final PreventivePlanAssignmentRepository preventivePlanAssignmentRepository;
    private final PreventivePlanRepository preventivePlanRepository;
    private final MachineRepository machineRepository;
    private final FunctionalCodeGenerator functionalCodeGenerator;

    /**
     * Obtiene una página de asignaciones preventivas.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de asignaciones por página
     * @return página de asignaciones preventivas, que puede estar vacía
     */
    // TODO: Extraer la conversión repetida de páginas a PageResponse.
    @Transactional(readOnly = true)
    public PageResponse<PreventivePlanAssignmentResponse> getAllPreventivePlanAssignments(int page, int size) {
        Page<PreventivePlanAssignment> preventivePlanAssignments = preventivePlanAssignmentRepository.findAll(
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventivePlanAssignments.getContent()
                        .stream()
                        .map(PreventivePlanAssignmentMapper::toResponse)
                        .toList(),
                preventivePlanAssignments.getNumber(),
                preventivePlanAssignments.getSize(),
                preventivePlanAssignments.getTotalElements(),
                preventivePlanAssignments.getTotalPages()
        );
    }

    /**
     * Obtiene una asignación preventiva por su ID.
     *
     * @param id ID de la asignación preventiva solicitada
     * @return datos de la asignación encontrada
     * @throws PreventivePlanAssignmentNotFoundException si no existe una asignación con el
     *                                                   ID indicado
     */
    @Transactional(readOnly = true)
    public PreventivePlanAssignmentResponse getPreventivePlanAssignmentById(Long id) {
        PreventivePlanAssignment preventivePlanAssignment = preventivePlanAssignmentRepository.findById(id)
                .orElseThrow(() -> new PreventivePlanAssignmentNotFoundException(
                        "No existe una asignación de plan preventivo con el ID " + id + "."
                ));

        return PreventivePlanAssignmentMapper.toResponse(preventivePlanAssignment);
    }

    /**
     * Obtiene una página de asignaciones preventivas cuyo código funcional contiene el texto indicado.
     *
     * <p>Elimina los espacios iniciales y finales antes de buscar.
     * Los resultados se ordenan por ID descendente.</p>
     *
     * @param page                         número de página. La primera página es la 0.
     * @param size                         número de asignaciones por página
     * @param preventivePlanAssignmentCode texto de búsqueda del código funcional
     * @return página de asignaciones preventivas coincidentes, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventivePlanAssignmentResponse> getPreventivePlanAssignmentsByCode(
            int page,
            int size,
            String preventivePlanAssignmentCode
    ) {
        Page<PreventivePlanAssignment> preventivePlanAssignments = preventivePlanAssignmentRepository.findByPreventivePlanAssignmentCodeContainingIgnoreCase(
                preventivePlanAssignmentCode.strip(),
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventivePlanAssignments.getContent()
                        .stream()
                        .map(PreventivePlanAssignmentMapper::toResponse)
                        .toList(),
                preventivePlanAssignments.getNumber(),
                preventivePlanAssignments.getSize(),
                preventivePlanAssignments.getTotalElements(),
                preventivePlanAssignments.getTotalPages()
        );
    }

    /**
     * Obtiene una página de asignaciones preventivas según su estado de activación.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page   número de página. La primera página es la 0.
     * @param size   número de asignaciones por página
     * @param active {@code true} para las asignaciones activas; {@code false} para las inactivas
     * @return página de asignaciones con el estado solicitado, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventivePlanAssignmentResponse> getPreventivePlanAssignmentsByActive(
            int page,
            int size,
            boolean active
    ) {
        Page<PreventivePlanAssignment> preventivePlanAssignments = preventivePlanAssignmentRepository.findByActive(
                active,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventivePlanAssignments.getContent()
                        .stream()
                        .map(PreventivePlanAssignmentMapper::toResponse)
                        .toList(),
                preventivePlanAssignments.getNumber(),
                preventivePlanAssignments.getSize(),
                preventivePlanAssignments.getTotalElements(),
                preventivePlanAssignments.getTotalPages()
        );
    }

    /**
     * Obtiene una página de asignaciones de planes preventivos configuradas para una máquina.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page      número de página. La primera página es la 0.
     * @param size      número de asignaciones por página
     * @param machineId ID de la máquina con la que filtrar
     * @return página de asignaciones de la máquina, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventivePlanAssignmentResponse> getPreventivePlanAssignmentsByMachineId(
            int page,
            int size,
            long machineId
    ) {
        Page<PreventivePlanAssignment> preventivePlanAssignments = preventivePlanAssignmentRepository.findByMachineId(
                machineId,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventivePlanAssignments.getContent()
                        .stream()
                        .map(PreventivePlanAssignmentMapper::toResponse)
                        .toList(),
                preventivePlanAssignments.getNumber(),
                preventivePlanAssignments.getSize(),
                preventivePlanAssignments.getTotalElements(),
                preventivePlanAssignments.getTotalPages()
        );
    }

    /**
     * Obtiene una página de asignaciones configuradas a partir de una plantilla preventiva.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page             número de página. La primera página es la 0.
     * @param size             número de asignaciones por página
     * @param preventivePlanId ID de la plantilla con la que filtrar
     * @return página de asignaciones de la plantilla, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventivePlanAssignmentResponse> getPreventivePlanAssignmentsByPreventivePlanId(
            int page,
            int size,
            long preventivePlanId
    ) {
        Page<PreventivePlanAssignment> preventivePlanAssignments = preventivePlanAssignmentRepository.findByPreventivePlanId(
                preventivePlanId,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventivePlanAssignments.getContent()
                        .stream()
                        .map(PreventivePlanAssignmentMapper::toResponse)
                        .toList(),
                preventivePlanAssignments.getNumber(),
                preventivePlanAssignments.getSize(),
                preventivePlanAssignments.getTotalElements(),
                preventivePlanAssignments.getTotalPages()
        );
    }

    /**
     * Asigna una plantilla preventiva a una máquina con su planificación inicial.
     *
     * <p>Comprueba que la plantilla y la máquina existan, estén activas y que la pareja esté
     * disponible. A continuación genera el código funcional y guarda la asignación. El código
     * y las dos relaciones son inmutables.</p>
     *
     * @param createPreventivePlanAssignmentRequest datos validados de la asignación y de su calendario inicial
     * @return datos de la asignación creada
     * @throws PreventivePlanNotFoundException                si no existe la plantilla indicada en la solicitud
     * @throws PreventivePlanInactiveException                si la plantilla indicada está inactiva
     * @throws MachineNotFoundException                       si no existe la máquina indicada en la solicitud
     * @throws MachineNotActiveException                      si la máquina indicada no está activa
     * @throws PreventivePlanAssignmentAlreadyExistsException si ya existe una asignación para la
     *                                                        plantilla y la máquina indicadas
     */
    @Transactional
    public PreventivePlanAssignmentResponse createPreventivePlanAssignment(
            @NonNull CreatePreventivePlanAssignmentRequest createPreventivePlanAssignmentRequest
    ) {
        PreventivePlan preventivePlan = preventivePlanRepository.findById(createPreventivePlanAssignmentRequest.preventivePlanId())
                .orElseThrow(() -> new PreventivePlanNotFoundException(
                        "No existe un plan preventivo con el ID " + createPreventivePlanAssignmentRequest.preventivePlanId() + "."
                ));

        if (!preventivePlan.isActive()) {
            throw new PreventivePlanInactiveException(
                    "El plan preventivo seleccionado no está activo."
            );
        }

        Machine machine = machineRepository.findById(createPreventivePlanAssignmentRequest.machineId())
                .orElseThrow(() -> new MachineNotFoundException(
                        "No existe una máquina con el ID " + createPreventivePlanAssignmentRequest.machineId() + "."
                ));

        if (machine.getStatus() != MachineStatus.ACTIVE) {
            throw new MachineNotActiveException(
                    "La máquina seleccionada no está activa."
            );
        }

        // TODO: Gestionar el conflicto de altas concurrentes para la misma pareja de plan y máquina.
        if (preventivePlanAssignmentRepository.existsByPreventivePlanIdAndMachineId(
                preventivePlan.getId(), machine.getId()
        )) {
            throw new PreventivePlanAssignmentAlreadyExistsException(
                    "Ya existe una asignación para el plan preventivo y la máquina seleccionados."
            );
        }

        String preventivePlanAssignmentCode = functionalCodeGenerator.generate(
                "PPA",
                preventivePlanAssignmentRepository::existsByPreventivePlanAssignmentCode
        );

        PreventivePlanAssignment preventivePlanAssignment = preventivePlanAssignmentRepository.save(
                new PreventivePlanAssignment(
                        preventivePlanAssignmentCode,
                        preventivePlan,
                        machine,
                        createPreventivePlanAssignmentRequest.intervalDays(),
                        createPreventivePlanAssignmentRequest.noticeDays(),
                        createPreventivePlanAssignmentRequest.nextDueDate()
                )
        );

        return PreventivePlanAssignmentMapper.toResponse(preventivePlanAssignment);
    }

    /**
     * Actualiza el calendario y la activación de una asignación preventiva existente.
     *
     * <p>No modifica la plantilla ni la máquina asociadas, que son relaciones inmutables. La
     * fecha del próximo vencimiento se reprograma de forma explícita con el valor indicado en la solicitud. La
     * desactivación está permitida independientemente del estado de ambas; para activar la
     * asignación, el plan debe estar activo y la máquina en estado {@link MachineStatus#ACTIVE}.
     * Estas condiciones se comprueban siempre que se solicita {@code active = true},
     * aunque la asignación ya esté activa.</p>
     *
     * @param id                                    ID de la asignación preventiva que se desea actualizar
     * @param updatePreventivePlanAssignmentRequest datos validados con los que actualizar el calendario y la activación
     * @return datos de la asignación actualizada
     * @throws PreventivePlanAssignmentNotFoundException si no existe una asignación con el
     *                                                   ID indicado
     * @throws PreventivePlanInactiveException           si se intenta activar la asignación y su plan está
     *                                                   inactivo
     * @throws MachineNotActiveException                 si se intenta activar la asignación y su máquina no está
     *                                                   activa
     */
    @Transactional
    public PreventivePlanAssignmentResponse updatePreventivePlanAssignment(
            Long id,
            @NonNull UpdatePreventivePlanAssignmentRequest updatePreventivePlanAssignmentRequest
    ) {
        PreventivePlanAssignment preventivePlanAssignment = preventivePlanAssignmentRepository.findById(id)
                .orElseThrow(() -> new PreventivePlanAssignmentNotFoundException(
                        "No existe una asignación de plan preventivo con el ID " + id + "."
                ));

        if (updatePreventivePlanAssignmentRequest.active()) {
            if (!preventivePlanAssignment.getPreventivePlan().isActive()) {
                throw new PreventivePlanInactiveException(
                        "El plan preventivo asociado debe estar activo para activar la asignación."
                );
            }

            Machine machine = preventivePlanAssignment.getMachine();

            if (machine.getStatus() != MachineStatus.ACTIVE) {
                throw new MachineNotActiveException(
                        "La máquina asociada debe estar activa para activar la asignación."
                );
            }
        }

        preventivePlanAssignment.changeIntervalDays(updatePreventivePlanAssignmentRequest.intervalDays());
        preventivePlanAssignment.changeNoticeDays(updatePreventivePlanAssignmentRequest.noticeDays());
        // TODO: Impedir reprogramar a un vencimiento ya generado para esta asignación;
        //  de lo contrario, la siguiente generación falla y revierte toda la transacción.
        preventivePlanAssignment.scheduleNextDueDate(updatePreventivePlanAssignmentRequest.nextDueDate());

        if (updatePreventivePlanAssignmentRequest.active()) {
            preventivePlanAssignment.activate();
        } else {
            preventivePlanAssignment.deactivate();
        }

        return PreventivePlanAssignmentMapper.toResponse(preventivePlanAssignment);
    }
}
