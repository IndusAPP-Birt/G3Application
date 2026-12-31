package eus.birtlh.g3.preventive;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.preventive.dto.execution.AssignInspectorToPreventiveRequest;
import eus.birtlh.g3.preventive.dto.execution.PreventiveResponse;
import eus.birtlh.g3.preventive.dto.execution.RecordPreventiveWorkRequest;
import eus.birtlh.g3.preventive.event.PreventiveAssignedEvent;
import eus.birtlh.g3.preventive.exception.assignment.InspectorDisabledException;
import eus.birtlh.g3.preventive.exception.assignment.InspectorNotAssignedToPreventiveException;
import eus.birtlh.g3.preventive.exception.execution.InvalidPreventiveDateRangeException;
import eus.birtlh.g3.preventive.exception.execution.InvalidPreventiveStatusTransitionException;
import eus.birtlh.g3.preventive.exception.execution.PreventiveNotFoundException;
import eus.birtlh.g3.preventive.exception.execution.PreventiveWorkReportRequiredException;
import eus.birtlh.g3.preventive.exception.execution.UserIsNotInspectorException;
import eus.birtlh.g3.preventive.mapper.PreventiveMapper;
import eus.birtlh.g3.preventive.mapper.PreventiveStatusMapper;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.exception.UserNotFoundException;
import eus.birtlh.g3.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Gestiona las consultas y el ciclo de ejecución de los preventivos.
 */
@Service
@RequiredArgsConstructor
public class PreventiveService {

    private final PreventiveRepository preventiveRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Obtiene las opciones del catálogo de estados de ejecución de los preventivos.
     *
     * @return lista de estados disponibles con su código y descripción
     */
    public List<CatalogOptionResponse> getAllStatuses() {
        return Arrays.stream(PreventiveStatus.values())
                .map(PreventiveStatusMapper::toResponse)
                .toList();
    }

    /**
     * Obtiene una página de preventivos.
     *
     * <p>Los resultados se ordenan por ID descendente. La transacción mantiene disponibles
     * la asignación de origen, el plan, la máquina, el inspector y el administrador asociado
     * durante la conversión mediante {@link PreventiveMapper}.</p>
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de preventivos por página
     * @return página de preventivos, que puede estar vacía
     */
    // TODO: Extraer la conversión repetida de páginas a PageResponse.
    @Transactional(readOnly = true)
    public PageResponse<PreventiveResponse> getAllPreventives(int page, int size) {
        Page<Preventive> preventives = preventiveRepository.findAll(
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventives.getContent()
                        .stream()
                        .map(PreventiveMapper::toResponse)
                        .toList(),
                preventives.getNumber(),
                preventives.getSize(),
                preventives.getTotalElements(),
                preventives.getTotalPages()
        );
    }

    /**
     * Obtiene un preventivo por su ID.
     *
     * @param id ID del preventivo solicitado
     * @return datos del preventivo encontrado
     * @throws PreventiveNotFoundException si no existe un preventivo con el ID indicado
     */
    @Transactional(readOnly = true)
    public PreventiveResponse getPreventiveById(Long id) {
        Preventive preventive = preventiveRepository.findById(id)
                .orElseThrow(() -> new PreventiveNotFoundException(
                        "No existe un preventivo con el ID " + id + "."
                ));

        return PreventiveMapper.toResponse(preventive);
    }

    /**
     * Obtiene una página de preventivos cuyo código funcional contiene el texto indicado.
     *
     * <p>Elimina los espacios iniciales y finales del texto antes de buscar.
     * La búsqueda no distingue entre mayúsculas y minúsculas.
     * Los resultados se ordenan por ID descendente.</p>
     *
     * @param page           número de página. La primera página es la 0.
     * @param size           número de preventivos por página
     * @param preventiveCode texto de búsqueda del código funcional
     * @return página de preventivos coincidentes, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventiveResponse> getPreventivesByCode(
            int page,
            int size,
            @NonNull String preventiveCode
    ) {
        Page<Preventive> preventives = preventiveRepository.findByPreventiveCodeContainingIgnoreCase(
                preventiveCode.strip(),
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventives.getContent()
                        .stream()
                        .map(PreventiveMapper::toResponse)
                        .toList(),
                preventives.getNumber(),
                preventives.getSize(),
                preventives.getTotalElements(),
                preventives.getTotalPages()
        );
    }

    /**
     * Obtiene una página de preventivos asociados a una plantilla preventiva.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page             número de página. La primera página es la 0.
     * @param size             número de preventivos por página
     * @param preventivePlanId ID de la plantilla preventiva con la que filtrar
     * @return página de preventivos de la plantilla, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventiveResponse> getPreventivesByPreventivePlanId(
            int page,
            int size,
            long preventivePlanId
    ) {
        Page<Preventive> preventives = preventiveRepository.findByPreventivePlanAssignmentPreventivePlanId(
                preventivePlanId,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventives.getContent()
                        .stream()
                        .map(PreventiveMapper::toResponse)
                        .toList(),
                preventives.getNumber(),
                preventives.getSize(),
                preventives.getTotalElements(),
                preventives.getTotalPages()
        );
    }

    /**
     * Obtiene los preventivos generados para la máquina indicada.
     *
     * @param page      número de página. La primera página es la 0.
     * @param size      número de preventivos por página
     * @param machineId ID de la máquina
     * @return página ordenada por ID descendente, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventiveResponse> getPreventivesByMachineId(
            int page,
            int size,
            long machineId
    ) {
        Page<PreventiveResponse> preventives = preventiveRepository
                .findByPreventivePlanAssignmentMachineId(
                        machineId,
                        PageRequest.of(
                                page,
                                size,
                                Sort.by("id").descending()
                        )
                )
                .map(PreventiveMapper::toResponse);

        return new PageResponse<>(
                preventives.getContent(),
                preventives.getNumber(),
                preventives.getSize(),
                preventives.getTotalElements(),
                preventives.getTotalPages()
        );
    }

    /**
     * Obtiene una página de preventivos según su estado.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page   número de página. La primera página es la 0.
     * @param size   número de preventivos por página
     * @param status estado con el que filtrar los preventivos
     * @return página de preventivos con el estado indicado, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventiveResponse> getPreventivesByStatus(
            int page,
            int size,
            PreventiveStatus status
    ) {
        Page<Preventive> preventives = preventiveRepository.findByStatus(
                status,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventives.getContent()
                        .stream()
                        .map(PreventiveMapper::toResponse)
                        .toList(),
                preventives.getNumber(),
                preventives.getSize(),
                preventives.getTotalElements(),
                preventives.getTotalPages()
        );
    }

    /**
     * Obtiene una página de preventivos asignados a un inspector.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page        número de página. La primera página es la 0.
     * @param size        número de preventivos por página
     * @param inspectorId ID del inspector con el que filtrar
     * @return página de preventivos asignados al inspector, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventiveResponse> getPreventivesByAssignedInspectorId(
            int page,
            int size,
            long inspectorId
    ) {
        Page<Preventive> preventives = preventiveRepository.findByAssignedInspectorId(
                inspectorId,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventives.getContent()
                        .stream()
                        .map(PreventiveMapper::toResponse)
                        .toList(),
                preventives.getNumber(),
                preventives.getSize(),
                preventives.getTotalElements(),
                preventives.getTotalPages()
        );
    }

    /**
     * Obtiene una página de preventivos cuya fecha prevista está comprendida en un rango de fechas
     * inclusivo.
     *
     * <p>El rango debe situar la fecha inicial antes o en la misma fecha que la final.
     * Los resultados se ordenan por ID descendente.</p>
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de preventivos por página
     * @param from fecha inicial del rango, incluida
     * @param to   fecha final del rango, incluida
     * @return página de preventivos previstos en el rango, que puede estar vacía
     * @throws InvalidPreventiveDateRangeException si {@code from} es posterior a {@code to}
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventiveResponse> getPreventivesByDueDate(
            int page,
            int size,
            @NonNull LocalDate from,
            LocalDate to
    ) {
        if (from.isAfter(to)) {
            throw new InvalidPreventiveDateRangeException(
                    "La fecha inicial no puede ser posterior a la fecha final."
            );
        }

        Page<Preventive> preventives =
                preventiveRepository.findByDueDateBetween(
                        from,
                        to,
                        PageRequest.of(
                                page,
                                size,
                                Sort.by("id").descending()
                        )
                );

        return new PageResponse<>(
                preventives.getContent().stream()
                        .map(PreventiveMapper::toResponse)
                        .toList(),
                preventives.getNumber(),
                preventives.getSize(),
                preventives.getTotalElements(),
                preventives.getTotalPages()
        );
    }

    /**
     * Obtiene una página de preventivos asignados al inspector indicado.
     *
     * <p>Si se proporciona un fragmento del código funcional, elimina sus espacios iniciales y finales
     * antes de buscar. Los resultados se ordenan por ID descendente.</p>
     *
     * @param page           número de página. La primera página es la 0.
     * @param size           número de preventivos por página
     * @param inspectorEmail correo electrónico del inspector autenticado, obtenido del sujeto del JWT
     * @param code           texto de búsqueda del código funcional, o {@code null} para consultar todos
     *                       los preventivos asignados
     * @return página de preventivos asignados al inspector que cumplen el filtro, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventiveResponse> getPreventivesByAuthenticatedAssignedInspector(
            int page,
            int size,
            String inspectorEmail,
            String code
    ) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by("id").descending()
        );

        Page<Preventive> preventives = code == null
                ? preventiveRepository.findByAssignedInspectorEmail(inspectorEmail, pageRequest)
                : preventiveRepository.findByAssignedInspectorEmailAndPreventiveCodeContainingIgnoreCase(
                inspectorEmail, code.strip(), pageRequest
        );

        return new PageResponse<>(
                preventives.getContent()
                        .stream()
                        .map(PreventiveMapper::toResponse)
                        .toList(),
                preventives.getNumber(),
                preventives.getSize(),
                preventives.getTotalElements(),
                preventives.getTotalPages()
        );
    }

    /**
     * Obtiene una página de preventivos asignados al inspector indicado con el estado solicitado.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page           número de página. La primera página es la 0.
     * @param size           número de preventivos por página
     * @param inspectorEmail correo electrónico del inspector asignado
     * @param status         estado por el que filtrar
     * @return página de preventivos coincidentes, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventiveResponse> getAssignedPreventivesByStatus(
            int page, int size, String inspectorEmail, PreventiveStatus status
    ) {
        Page<PreventiveResponse> preventives = preventiveRepository.findByAssignedInspectorEmailAndStatus(
                inspectorEmail,
                status,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        ).map(PreventiveMapper::toResponse);

        return new PageResponse<>(
                preventives.getContent(),
                preventives.getNumber(),
                preventives.getSize(),
                preventives.getTotalElements(),
                preventives.getTotalPages()
        );
    }

    /**
     * Obtiene una página de preventivos asignados por el administrador autenticado.
     *
     * <p>Filtra por el correo electrónico del administrador que realizó la asignación.
     * El controlador obtiene ese correo del sujeto del JWT. Los resultados se ordenan por ID descendente.</p>
     *
     * @param page               número de página. La primera página es la 0.
     * @param size               número de preventivos por página
     * @param administratorEmail correo electrónico del administrador autenticado
     * @return página de preventivos asignados por el administrador autenticado, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventiveResponse> getPreventivesAssignedByAuthenticatedAdministrator(
            int page,
            int size,
            String administratorEmail
    ) {
        Page<Preventive> preventives = preventiveRepository.findByAssignedByAdministratorEmail(
                administratorEmail,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventives.getContent()
                        .stream()
                        .map(PreventiveMapper::toResponse)
                        .toList(),
                preventives.getNumber(),
                preventives.getSize(),
                preventives.getTotalElements(),
                preventives.getTotalPages()
        );
    }

    /**
     * Asigna o reasigna el preventivo a un inspector habilitado.
     *
     * <p>La asignación inicial pasa el preventivo de pendiente a asignado. En estado asignado
     * o en progreso, cambiar el inspector conserva el estado, la fecha de inicio, el trabajo
     * registrado y las incidencias vinculadas. Cada cambio registra el administrador y la fecha de la asignación vigente
     * y publica un {@link PreventiveAssignedEvent} tras sincronizar la entidad.</p>
     *
     * <p>Si el inspector solicitado ya es el responsable y sigue habilitado, devuelve el
     * preventivo con sus fechas originales y omite la publicación del evento.</p>
     *
     * @param id                                 ID del preventivo al que se asignará el inspector
     * @param assignInspectorToPreventiveRequest solicitud con el ID del inspector que recibirá la asignación
     * @param administratorEmail                 correo electrónico del administrador autenticado
     * @return datos del preventivo con el inspector y el administrador de la asignación
     * @throws PreventiveNotFoundException                si no existe un preventivo con el ID indicado
     * @throws UserNotFoundException                      si no existe un usuario con el ID indicado o no se encuentra al
     *                                                    administrador autenticado
     * @throws UserIsNotInspectorException                si el usuario indicado no tiene el rol de inspector
     * @throws InspectorDisabledException                 si el inspector indicado está deshabilitado
     * @throws InvalidPreventiveStatusTransitionException si el preventivo está completado
     */
    @Transactional
    public PreventiveResponse assignInspectorToPreventive(
            long id,
            AssignInspectorToPreventiveRequest assignInspectorToPreventiveRequest,
            String administratorEmail
    ) {
        Preventive preventive = preventiveRepository.findById(id)
                .orElseThrow(() -> new PreventiveNotFoundException(
                        "No existe un preventivo con el ID " + id + "."
                ));

        if (preventive.getStatus() == PreventiveStatus.COMPLETED) {
            throw new InvalidPreventiveStatusTransitionException(
                    "No se puede cambiar el inspector de un preventivo completado."
            );
        }

        User inspector = userRepository.findById(assignInspectorToPreventiveRequest.inspectorId())
                .orElseThrow(() -> new UserNotFoundException(
                        "No existe un usuario con el ID " + assignInspectorToPreventiveRequest.inspectorId() + "."
                ));

        if (inspector.getRole() != Role.ROLE_INSPECTOR) {
            throw new UserIsNotInspectorException(
                    "El usuario indicado no tiene el rol de inspector."
            );
        }

        if (!inspector.isEnabled()) {
            throw new InspectorDisabledException(
                    "El inspector indicado no está habilitado."
            );
        }

        User administrator = userRepository.findByEmail(administratorEmail)
                .orElseThrow(() -> new UserNotFoundException(
                        "Administrador autenticado no encontrado."
                ));

        boolean reassignment = preventive.getStatus() != PreventiveStatus.PENDING;

        if (reassignment) {
            if (inspector.getId().equals(preventive.getAssignedInspector().getId())) {
                return PreventiveMapper.toResponse(preventive);
            }

            preventive.reassignInspector(inspector, administrator);
        } else {
            preventive.assignInspector(inspector, administrator);
        }

        preventiveRepository.flush();

        applicationEventPublisher.publishEvent(
                new PreventiveAssignedEvent(preventive.getId(), inspector.getId(), reassignment)
        );

        return PreventiveMapper.toResponse(preventive);
    }

    /**
     * Inicia un preventivo que ya tiene un inspector asignado.
     *
     * <p>Solo permite la transición desde {@link PreventiveStatus#ASSIGNED}. La entidad registra
     * el momento de inicio y cambia el estado a {@link PreventiveStatus#IN_PROGRESS}.</p>
     *
     * @param id                          ID del preventivo que se desea iniciar
     * @param authenticatedInspectorEmail correo electrónico del inspector autenticado
     * @return datos del preventivo iniciado
     * @throws PreventiveNotFoundException                si no existe un preventivo con el ID indicado
     * @throws UserNotFoundException                      si no existe el inspector identificado por el token
     * @throws InspectorNotAssignedToPreventiveException  si el preventivo no está asignado al
     *                                                    inspector autenticado
     * @throws InvalidPreventiveStatusTransitionException si el preventivo no está en estado {@link PreventiveStatus#ASSIGNED}
     */
    @Transactional
    public PreventiveResponse startPreventive(
            long id,
            String authenticatedInspectorEmail
    ) {
        Preventive preventive = preventiveRepository.findById(id)
                .orElseThrow(() -> new PreventiveNotFoundException(
                        "No existe un preventivo con el ID " + id + "."
                ));

        validateInspectorAssignment(preventive, authenticatedInspectorEmail);

        if (preventive.getStatus() != PreventiveStatus.ASSIGNED) {
            throw new InvalidPreventiveStatusTransitionException(
                    "Solo se puede iniciar un preventivo asignado."
            );
        }

        preventive.start();
        preventiveRepository.flush();

        return PreventiveMapper.toResponse(preventive);
    }

    /**
     * Registra o corrige el trabajo realizado en un preventivo en progreso.
     *
     * <p>Solo permite registrar el informe mientras el preventivo está en
     * {@link PreventiveStatus#IN_PROGRESS}; esta operación no modifica su estado.</p>
     *
     * @param id                          ID del preventivo en el que se registra el trabajo
     * @param recordPreventiveWorkRequest solicitud con la descripción del trabajo realizado
     * @param authenticatedInspectorEmail correo electrónico del inspector autenticado
     * @return datos del preventivo con el trabajo realizado actualizado
     * @throws PreventiveNotFoundException                si no existe un preventivo con el ID indicado
     * @throws UserNotFoundException                      si no existe el inspector identificado por el token
     * @throws InspectorNotAssignedToPreventiveException  si el preventivo no está asignado al
     *                                                    inspector autenticado
     * @throws InvalidPreventiveStatusTransitionException si el preventivo no está en progreso
     */
    @Transactional
    public PreventiveResponse recordWorkPerformed(
            long id,
            RecordPreventiveWorkRequest recordPreventiveWorkRequest,
            String authenticatedInspectorEmail
    ) {
        Preventive preventive = preventiveRepository.findById(id)
                .orElseThrow(() -> new PreventiveNotFoundException(
                        "No existe un preventivo con el ID " + id + "."
                ));

        validateInspectorAssignment(preventive, authenticatedInspectorEmail);

        if (preventive.getStatus() != PreventiveStatus.IN_PROGRESS) {
            throw new InvalidPreventiveStatusTransitionException(
                    "Solo se puede registrar el trabajo realizado en un preventivo en progreso."
            );
        }

        preventive.recordWorkPerformed(recordPreventiveWorkRequest.workPerformed());
        preventiveRepository.flush();

        return PreventiveMapper.toResponse(preventive);
    }

    /**
     * Completa un preventivo en progreso que tiene trabajo registrado.
     *
     * <p>Solo permite la transición desde {@link PreventiveStatus#IN_PROGRESS}. La entidad
     * comprueba que exista un informe de trabajo antes de registrar la finalización y cambiar el
     * estado a {@link PreventiveStatus#COMPLETED}.</p>
     *
     * @param id                          ID del preventivo que se desea completar
     * @param authenticatedInspectorEmail correo electrónico del inspector autenticado
     * @return datos del preventivo completado
     * @throws PreventiveNotFoundException                si no existe un preventivo con el ID indicado
     * @throws UserNotFoundException                      si no existe el inspector identificado por el token
     * @throws InspectorNotAssignedToPreventiveException  si el preventivo no está asignado al
     *                                                    inspector autenticado
     * @throws InvalidPreventiveStatusTransitionException si el preventivo no está en progreso
     * @throws PreventiveWorkReportRequiredException      si no se ha registrado trabajo realizado
     */
    @Transactional
    public PreventiveResponse completePreventive(
            long id,
            String authenticatedInspectorEmail
    ) {
        Preventive preventive = preventiveRepository.findById(id)
                .orElseThrow(() -> new PreventiveNotFoundException(
                        "No existe un preventivo con el ID " + id + "."
                ));

        validateInspectorAssignment(preventive, authenticatedInspectorEmail);

        if (preventive.getStatus() != PreventiveStatus.IN_PROGRESS) {
            throw new InvalidPreventiveStatusTransitionException(
                    "Solo se puede completar un preventivo en progreso."
            );
        }

        preventive.complete();
        preventiveRepository.flush();

        return PreventiveMapper.toResponse(preventive);
    }

    /**
     * Comprueba que el inspector autenticado sea el responsable asignado al preventivo.
     *
     * @param preventive                  preventivo sobre el que se solicita una operación de ejecución
     * @param authenticatedInspectorEmail correo electrónico del inspector autenticado
     * @throws UserNotFoundException                     si no existe el inspector identificado por el token
     * @throws InspectorNotAssignedToPreventiveException si el preventivo no está asignado al
     *                                                   inspector autenticado
     */
    private void validateInspectorAssignment(
            @NonNull Preventive preventive,
            String authenticatedInspectorEmail
    ) {
        User authenticatedInspector = userRepository.findByEmail(authenticatedInspectorEmail)
                .orElseThrow(() -> new UserNotFoundException(
                        "Inspector autenticado no encontrado."
                ));

        if (
                preventive.getAssignedInspector() == null
                        || !preventive.getAssignedInspector().getId().equals(authenticatedInspector.getId())
        ) {
            throw new InspectorNotAssignedToPreventiveException(
                    "El preventivo no está asignado al inspector autenticado."
            );
        }
    }
}
