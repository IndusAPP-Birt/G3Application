package eus.birtlh.g3.incident;

import eus.birtlh.g3.common.FunctionalCodeGenerator;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.incident.dto.AssignMaintenanceTechnicianToIncidentRequest;
import eus.birtlh.g3.incident.dto.CreateIncidentRequest;
import eus.birtlh.g3.incident.dto.IncidentActionResponse;
import eus.birtlh.g3.incident.dto.IncidentDetailResponse;
import eus.birtlh.g3.incident.dto.IncidentResponse;
import eus.birtlh.g3.incident.dto.RecordIncidentActionRequest;
import eus.birtlh.g3.incident.event.IncidentAssignedEvent;
import eus.birtlh.g3.incident.event.IncidentResolutionRejectedEvent;
import eus.birtlh.g3.incident.event.IncidentResponsibleInspectorReassignedEvent;
import eus.birtlh.g3.incident.exception.IncidentAccessDeniedException;
import eus.birtlh.g3.incident.exception.IncidentActionNotFoundException;
import eus.birtlh.g3.incident.exception.IncidentActionRequiredException;
import eus.birtlh.g3.incident.exception.IncidentNotFoundException;
import eus.birtlh.g3.incident.exception.InvalidIncidentStatusTransitionException;
import eus.birtlh.g3.incident.exception.MaintenanceTechnicianNotAssignedToIncidentException;
import eus.birtlh.g3.incident.exception.UserIsNotMaintenanceTechnicianException;
import eus.birtlh.g3.incident.mapper.IncidentActionMapper;
import eus.birtlh.g3.incident.mapper.IncidentMapper;
import eus.birtlh.g3.incident.mapper.IncidentSeverityMapper;
import eus.birtlh.g3.incident.mapper.IncidentStatusMapper;
import eus.birtlh.g3.incident.repository.IncidentActionRepository;
import eus.birtlh.g3.incident.repository.IncidentRepository;
import eus.birtlh.g3.preventive.Preventive;
import eus.birtlh.g3.preventive.PreventiveStatus;
import eus.birtlh.g3.preventive.exception.assignment.InspectorDisabledException;
import eus.birtlh.g3.preventive.exception.assignment.InspectorNotAssignedToPreventiveException;
import eus.birtlh.g3.preventive.exception.execution.InvalidPreventiveStatusTransitionException;
import eus.birtlh.g3.preventive.exception.execution.PreventiveNotFoundException;
import eus.birtlh.g3.preventive.exception.execution.UserIsNotInspectorException;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.exception.UserNotFoundException;
import eus.birtlh.g3.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

/**
 * Gestiona las consultas y el ciclo de trabajo de las incidencias de mantenimiento.
 */
@Service
@RequiredArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final PreventiveRepository preventiveRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final IncidentActionRepository incidentActionRepository;
    private final FunctionalCodeGenerator functionalCodeGenerator;

    /**
     * Obtiene las opciones del catálogo de niveles de gravedad de las incidencias.
     *
     * @return lista de niveles de gravedad con su código y descripción
     */
    public List<CatalogOptionResponse> getAllSeverities() {
        return Arrays.stream(IncidentSeverity.values())
                .map(IncidentSeverityMapper::toResponse)
                .toList();
    }

    /**
     * Obtiene las opciones del catálogo de estados de las incidencias.
     *
     * @return lista de estados disponibles con su código y descripción
     */
    public List<CatalogOptionResponse> getAllStatuses() {
        return Arrays.stream(IncidentStatus.values())
                .map(IncidentStatusMapper::toResponse)
                .toList();
    }

    /**
     * Obtiene una página de incidencias como DTOs de respuesta.
     *
     * <p>Los resultados se ordenan por ID descendente. La transacción mantiene disponibles el preventivo y los usuarios relacionados
     * durante la conversión mediante {@link IncidentMapper}.</p>
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de incidencias por página
     * @return página de incidencias, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getAllIncidents(int page, int size) {
        Page<Incident> incidents = incidentRepository.findAll(
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                incidents.getContent()
                        .stream()
                        .map(IncidentMapper::toResponse)
                        .toList(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages()
        );
    }

    /**
     * Obtiene una página de incidencias cuyo código funcional contiene el texto indicado.
     *
     * <p>Elimina los espacios iniciales y finales antes de buscar.
     * Los resultados se ordenan por ID descendente.</p>
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de incidencias por página
     * @param code texto de búsqueda del código funcional
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getIncidentsByCode(
            int page,
            int size,
            @NonNull String code
    ) {
        Page<Incident> incidents = incidentRepository.findByIncidentCodeContainingIgnoreCase(
                code.strip(),
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                incidents.getContent().stream()
                        .map(IncidentMapper::toResponse)
                        .toList(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages()
        );
    }

    /**
     * Obtiene una página de incidencias filtradas por estado.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page   número de página. La primera página es la 0.
     * @param size   número de incidencias por página
     * @param status estado por el que se filtran las incidencias
     * @return página de incidencias con el estado indicado, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getIncidentsByStatus(
            int page,
            int size,
            IncidentStatus status
    ) {
        Page<Incident> incidents = incidentRepository.findByStatus(
                status,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                incidents.getContent()
                        .stream()
                        .map(IncidentMapper::toResponse)
                        .toList(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages()
        );
    }

    /**
     * Obtiene una página de incidencias filtradas por gravedad.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page     número de página. La primera página es la 0.
     * @param size     número de incidencias por página
     * @param severity nivel de gravedad por el que se filtran las incidencias
     * @return página de incidencias con la gravedad indicada, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getIncidentsBySeverity(
            int page,
            int size,
            IncidentSeverity severity
    ) {
        Page<Incident> incidents = incidentRepository.findBySeverity(
                severity,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                incidents.getContent()
                        .stream()
                        .map(IncidentMapper::toResponse)
                        .toList(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages()
        );
    }

    /**
     * Obtiene las incidencias comunicadas en los preventivos de la máquina indicada.
     *
     * @param page      número de página. La primera página es la 0.
     * @param size      número de incidencias por página
     * @param machineId ID de la máquina
     * @return página ordenada por ID descendente, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getIncidentsByMachineId(
            int page,
            int size,
            long machineId
    ) {
        Page<IncidentResponse> incidents = incidentRepository
                .findByPreventivePreventivePlanAssignmentMachineId(
                        machineId,
                        PageRequest.of(
                                page,
                                size,
                                Sort.by("id").descending()
                        )
                )
                .map(IncidentMapper::toResponse);

        return new PageResponse<>(
                incidents.getContent(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages()
        );
    }

    /**
     * Obtiene una página de incidencias asociadas a un preventivo.
     *
     * <p>La autorización de la consulta corresponde a la configuración de seguridad. Tanto la
     * administración como los inspectores autorizados pueden consultar las incidencias de
     * cualquier preventivo. Antes de realizar la consulta, se valida que el preventivo exista.</p>
     *
     * @param page         número de página. La primera página es la 0.
     * @param size         número de incidencias por página
     * @param preventiveId ID del preventivo solicitado
     * @return página de incidencias asociadas al preventivo, que puede estar vacía
     * @throws PreventiveNotFoundException si no existe el preventivo indicado
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getIncidentsByPreventiveId(
            int page,
            int size,
            Long preventiveId
    ) {
        if (!preventiveRepository.existsById(preventiveId)) {
            throw new PreventiveNotFoundException(
                    "No existe un preventivo con el ID " + preventiveId + "."
            );
        }

        Page<Incident> incidents = incidentRepository.findAllByPreventiveId(
                preventiveId,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                incidents.getContent()
                        .stream()
                        .map(IncidentMapper::toResponse)
                        .toList(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages()
        );
    }

    /**
     * Obtiene una página de incidencias asignadas a un técnico concreto.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page         número de página. La primera página es la 0.
     * @param size         número de incidencias por página
     * @param technicianId ID del técnico asignado a las incidencias
     * @return página de incidencias asignadas al técnico, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getIncidentsByAssignedTechnicianId(
            int page,
            int size,
            Long technicianId
    ) {
        Page<Incident> incidents = incidentRepository.findByAssignedTechnicianId(
                technicianId,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                incidents.getContent()
                        .stream()
                        .map(IncidentMapper::toResponse)
                        .toList(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages()
        );
    }

    /**
     * Obtiene una página de incidencias comunicadas por un inspector concreto.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page        número de página. La primera página es la 0.
     * @param size        número de incidencias por página
     * @param inspectorId ID del inspector que comunicó las incidencias
     * @return página de incidencias comunicadas por el inspector, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getIncidentsByReportedByInspectorId(
            int page,
            int size,
            Long inspectorId
    ) {
        Page<Incident> incidents = incidentRepository.findByReportedByInspectorId(
                inspectorId,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                incidents.getContent()
                        .stream()
                        .map(IncidentMapper::toResponse)
                        .toList(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages()
        );
    }

    /**
     * Obtiene una página de incidencias asignadas al técnico indicado.
     *
     * <p>Si se proporciona un fragmento del código funcional, elimina sus espacios iniciales y finales
     * antes de buscar. Los resultados se ordenan por ID descendente.</p>
     *
     * @param page            número de página. La primera página es la 0.
     * @param size            número de incidencias por página
     * @param technicianEmail correo electrónico del técnico autenticado, obtenido del sujeto del JWT
     * @param code            texto de búsqueda del código funcional, o {@code null} para consultar todas
     *                        las incidencias asignadas
     * @return página de incidencias asignadas al técnico que cumplen el filtro, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getIncidentsByAssignedTechnicianEmail(
            int page,
            int size,
            String technicianEmail,
            String code
    ) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by("id").descending()
        );

        Page<Incident> incidents = code == null
                ? incidentRepository.findByAssignedTechnicianEmail(technicianEmail, pageRequest)
                : incidentRepository.findByAssignedTechnicianEmailAndIncidentCodeContainingIgnoreCase(
                        technicianEmail,
                        code.strip(),
                        pageRequest
                );

        return new PageResponse<>(
                incidents.getContent().stream()
                        .map(IncidentMapper::toResponse)
                        .toList(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages()
        );
    }

    /**
     * Obtiene una página de incidencias asignadas al técnico indicado con el estado solicitado.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page            número de página. La primera página es la 0.
     * @param size            número de incidencias por página
     * @param technicianEmail correo electrónico del técnico asignado
     * @param status          estado por el que filtrar
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getAssignedIncidentsByStatus(
            int page,
            int size,
            String technicianEmail,
            IncidentStatus status
    ) {
        Page<IncidentResponse> incidents = incidentRepository.findByAssignedTechnicianEmailAndStatus(
                technicianEmail,
                status,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        ).map(IncidentMapper::toResponse);

        return new PageResponse<>(
                incidents.getContent(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages()
        );
    }

    /**
     * Busca las incidencias asignadas al técnico indicado con el nivel de gravedad solicitado.
     * Los resultados se ordenan por ID descendente.
     *
     * @param page            número de página, a partir de cero
     * @param size            número de incidencias por página
     * @param technicianEmail correo electrónico del técnico asignado
     * @param severity        nivel de gravedad por el que filtrar
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getAssignedIncidentsBySeverity(
            int page,
            int size,
            String technicianEmail,
            IncidentSeverity severity
    ) {
        Page<Incident> incidents = incidentRepository.findByAssignedTechnicianEmailAndSeverity(
                technicianEmail,
                severity,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );
        return toIncidentPageResponse(incidents);
    }

    /**
     * Obtiene una página de incidencias comunicadas por un inspector.
     *
     * <p>El correo recibido identifica al inspector autenticado y limita el resultado a las
     * incidencias que ha comunicado, incluidas las transferidas a otro responsable.
     * Elimina los espacios iniciales y finales del fragmento antes de buscar.</p>
     *
     * @param page           número de página. La primera página es la 0.
     * @param size           número de incidencias por página
     * @param inspectorEmail correo electrónico del inspector que comunicó las incidencias
     * @param code           texto de búsqueda del código funcional, o {@code null} para listar sin ese filtro
     * @return página de incidencias comunicadas por el inspector, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getIncidentsByReportedByInspectorEmail(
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

        Page<Incident> incidents = code == null
                ? incidentRepository.findByReportedByInspectorEmail(inspectorEmail, pageRequest)
                : incidentRepository.findByReportedByInspectorEmailAndIncidentCodeContainingIgnoreCase(
                        inspectorEmail,
                        code.strip(),
                        pageRequest
                );

        return new PageResponse<>(
                incidents.getContent()
                        .stream()
                        .map(IncidentMapper::toResponse)
                        .toList(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages()
        );
    }

    /**
     * Obtiene una página de incidencias comunicadas por el inspector indicado con el estado solicitado.
     *
     * <p>Incluye las incidencias transferidas a otro responsable. Los resultados se ordenan por ID descendente.</p>
     *
     * @param page           número de página. La primera página es la 0.
     * @param size           número de incidencias por página
     * @param inspectorEmail correo electrónico del inspector que comunicó las incidencias
     * @param status         estado por el que filtrar
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getReportedIncidentsByStatus(
            int page,
            int size,
            String inspectorEmail,
            IncidentStatus status
    ) {
        Page<IncidentResponse> incidents = incidentRepository.findByReportedByInspectorEmailAndStatus(
                inspectorEmail,
                status,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        ).map(IncidentMapper::toResponse);

        return new PageResponse<>(
                incidents.getContent(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages()
        );
    }

    /**
     * Busca las incidencias que comunicó el inspector indicado con el nivel de gravedad solicitado,
     * incluidas las transferidas a otro responsable.
     * Los resultados se ordenan por ID descendente.
     *
     * @param page           número de página, a partir de cero
     * @param size           número de incidencias por página
     * @param inspectorEmail correo electrónico del inspector que comunicó las incidencias
     * @param severity       nivel de gravedad por el que filtrar
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getReportedIncidentsBySeverity(
            int page,
            int size,
            String inspectorEmail,
            IncidentSeverity severity
    ) {
        Page<Incident> incidents = incidentRepository.findByReportedByInspectorEmailAndSeverity(
                inspectorEmail,
                severity,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );
        return toIncidentPageResponse(incidents);
    }

    /**
     * Obtiene una página de incidencias a cargo del inspector indicado.
     *
     * @param page           número de página. La primera página es la 0.
     * @param size           número de incidencias por página
     * @param inspectorEmail correo electrónico del inspector responsable
     * @return página de incidencias ordenada por ID descendente, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getIncidentsByResponsibleInspectorEmail(
            int page,
            int size,
            String inspectorEmail
    ) {
        Page<Incident> incidents = incidentRepository.findByResponsibleInspectorEmail(
                inspectorEmail,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );
        return toIncidentPageResponse(incidents);
    }

    /**
     * Busca incidencias a cargo del inspector indicado por coincidencia parcial del código funcional.
     *
     * @param page           número de página. La primera página es la 0.
     * @param size           número de incidencias por página
     * @param inspectorEmail correo electrónico del inspector responsable
     * @param code           texto de búsqueda, al que se le recortan los espacios iniciales y finales
     * @return página de incidencias coincidentes ordenada por ID descendente, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getManagedIncidentsByCode(
            int page,
            int size,
            String inspectorEmail,
            @NonNull String code
    ) {
        Page<Incident> incidents = incidentRepository.findByResponsibleInspectorEmailAndIncidentCodeContainingIgnoreCase(
                inspectorEmail,
                code.strip(),
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );
        return toIncidentPageResponse(incidents);
    }

    /**
     * Obtiene una página de incidencias a cargo del inspector indicado con el estado solicitado.
     *
     * @param page           número de página. La primera página es la 0.
     * @param size           número de incidencias por página
     * @param inspectorEmail correo electrónico del inspector responsable
     * @param status         estado por el que filtrar
     * @return página de incidencias coincidentes ordenada por ID descendente, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getManagedIncidentsByStatus(
            int page,
            int size,
            String inspectorEmail,
            IncidentStatus status
    ) {
        Page<Incident> incidents = incidentRepository.findByResponsibleInspectorEmailAndStatus(
                inspectorEmail,
                status,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );
        return toIncidentPageResponse(incidents);
    }

    /**
     * Busca las incidencias a cargo del inspector responsable vigente con el nivel de gravedad solicitado.
     * Los resultados se ordenan por ID descendente.
     *
     * @param page           número de página, a partir de cero
     * @param size           número de incidencias por página
     * @param inspectorEmail correo electrónico del inspector responsable vigente
     * @param severity       nivel de gravedad por el que filtrar
     * @return página de incidencias coincidentes, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponse> getManagedIncidentsBySeverity(
            int page,
            int size,
            String inspectorEmail,
            IncidentSeverity severity
    ) {
        Page<Incident> incidents = incidentRepository.findByResponsibleInspectorEmailAndSeverity(
                inspectorEmail,
                severity,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );
        return toIncidentPageResponse(incidents);
    }

    /**
     * Obtiene el detalle de una incidencia por su ID.
     *
     * <p>Incluye las actuaciones de trabajo y los rechazos en orden cronológico. El detalle
     * está disponible para administración, para el inspector que comunicó la incidencia,
     * para el inspector responsable y para el técnico actualmente asignado.</p>
     *
     * @param id                     ID de la incidencia solicitada
     * @param authenticatedUserEmail correo electrónico del usuario autenticado
     * @return DTO público de detalle de la incidencia encontrada
     * @throws IncidentNotFoundException     si no existe una incidencia con el ID indicado
     * @throws UserNotFoundException         si no existe el usuario identificado por el token
     * @throws IncidentAccessDeniedException si el usuario no puede consultar la incidencia
     */
    @Transactional(readOnly = true)
    public IncidentDetailResponse getIncidentById(Long id, String authenticatedUserEmail) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "No existe una incidencia con el ID " + id + "."
                ));

        validateUserCanViewIncident(incident, authenticatedUserEmail);

        List<IncidentAction> actions =
                incidentActionRepository.findByIncidentIdOrderByCreatedAtAsc(id);

        return IncidentMapper.toDetailResponse(incident, actions);
    }

    /**
     * Consulta una actuación de trabajo o un rechazo dentro de una incidencia que el usuario puede ver.
     *
     * @param incidentId             ID de la incidencia
     * @param incidentActionId       ID de la actuación
     * @param authenticatedUserEmail correo electrónico del usuario autenticado
     * @return DTO público de la actuación encontrada
     * @throws IncidentNotFoundException       si no existe la incidencia
     * @throws UserNotFoundException           si no existe el usuario identificado por el token
     * @throws IncidentAccessDeniedException   si el usuario no puede consultar la incidencia
     * @throws IncidentActionNotFoundException si la incidencia no contiene la actuación indicada
     */
    @Transactional(readOnly = true)
    public IncidentActionResponse getIncidentActionById(
            Long incidentId,
            Long incidentActionId,
            String authenticatedUserEmail
    ) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "No existe una incidencia con el ID " + incidentId + "."
                ));

        validateUserCanViewIncident(incident, authenticatedUserEmail);

        IncidentAction incidentAction = incidentActionRepository.findByIdAndIncidentId(incidentActionId, incidentId)
                .orElseThrow(() -> new IncidentActionNotFoundException(
                        "No existe una actuación con el ID " + incidentActionId
                                + " en la incidencia con el ID " + incidentId + "."
                ));

        return IncidentActionMapper.toResponse(incidentAction);
    }

    /**
     * Busca actuaciones de trabajo y rechazos por coincidencia parcial del código de la entrada ({@code ACT} o {@code REJ}).
     *
     * <p>Recorta los espacios de los extremos del texto y busca sin distinguir entre mayúsculas
     * y minúsculas. Aplica la visibilidad según el rol antes de paginar y calcular el total.
     * Los resultados se ordenan por ID descendente.</p>
     *
     * @param page                   número de página. La primera página es la 0.
     * @param size                   número de resultados por página
     * @param code                   fragmento del código funcional de la entrada
     * @param authenticatedUserEmail correo electrónico del usuario autenticado
     * @return página de coincidencias accesibles, que puede estar vacía
     * @throws UserNotFoundException         si no existe el usuario identificado por el token
     * @throws IncidentAccessDeniedException si el rol del usuario no permite buscar actuaciones
     */
    @Transactional(readOnly = true)
    public PageResponse<IncidentActionResponse> getIncidentActionsByCode(
            int page,
            int size,
            @NonNull String code,
            String authenticatedUserEmail
    ) {
        User authenticatedUser = userRepository.findByEmail(authenticatedUserEmail)
                .orElseThrow(() -> new UserNotFoundException(
                        "Usuario autenticado no encontrado."
                ));

        String fragment = code.strip();
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by("id").descending()
        );

        Role role = authenticatedUser.getRole();
        Page<IncidentAction> actions;
        if (role == Role.ROLE_ADMINISTRATOR) {
            actions = incidentActionRepository.findByIncidentActionCodeContainingIgnoreCase(fragment, pageRequest);
        } else if (role == Role.ROLE_INSPECTOR) {
            actions = incidentActionRepository.findVisibleToInspectorByCode(
                    authenticatedUser.getId(), fragment, pageRequest
            );
        } else if (role == Role.ROLE_MAINTENANCE_TECHNICIAN) {
            actions = incidentActionRepository.findByIncidentAssignedTechnicianIdAndIncidentActionCodeContainingIgnoreCase(
                    authenticatedUser.getId(), fragment, pageRequest
            );
        } else {
            throw new IncidentAccessDeniedException("El usuario autenticado no puede buscar actuaciones.");
        }

        return new PageResponse<>(
                actions.getContent().stream()
                        .map(IncidentActionMapper::toResponse)
                        .toList(),
                actions.getNumber(),
                actions.getSize(),
                actions.getTotalElements(),
                actions.getTotalPages()
        );
    }

    /**
     * Crea una incidencia abierta en un preventivo que está en ejecución.
     *
     * <p>El correo autenticado identifica al inspector que comunica la incidencia. Solo se
     * permite la creación si dicho inspector es el asignado al preventivo y este se encuentra en
     * {@link PreventiveStatus#IN_PROGRESS}. Antes de persistirla, se genera su código funcional
     * único. La incidencia se crea inicialmente con estado {@link IncidentStatus#OPEN}.</p>
     *
     * @param preventiveId                ID del preventivo en el que se ha detectado el problema
     * @param createIncidentRequest       solicitud con la descripción y la gravedad de la incidencia
     * @param authenticatedInspectorEmail correo electrónico del inspector autenticado
     * @return representación pública de la incidencia creada
     * @throws PreventiveNotFoundException                si no existe el preventivo indicado
     * @throws UserNotFoundException                      si no existe el inspector autenticado
     * @throws InspectorNotAssignedToPreventiveException  si el inspector no está asignado al
     *                                                    preventivo
     * @throws InvalidPreventiveStatusTransitionException si el preventivo no está en progreso
     */
    @Transactional
    public IncidentResponse createIncident(
            long preventiveId,
            CreateIncidentRequest createIncidentRequest,
            String authenticatedInspectorEmail
    ) {
        Preventive preventive = preventiveRepository.findById(preventiveId)
                .orElseThrow(() -> new PreventiveNotFoundException(
                        "No existe un preventivo con el ID " + preventiveId + "."
                ));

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

        if (preventive.getStatus() != PreventiveStatus.IN_PROGRESS) {
            throw new InvalidPreventiveStatusTransitionException(
                    "Solo se pueden comunicar incidencias en un preventivo en progreso."
            );
        }

        String incidentCode = functionalCodeGenerator.generate(
                "INC",
                incidentRepository::existsByIncidentCode
        );

        Incident incident = incidentRepository.save(
                new Incident(
                        incidentCode,
                        preventive,
                        createIncidentRequest.description(),
                        createIncidentRequest.severity(),
                        authenticatedInspector
                )
        );

        incidentRepository.flush();

        return IncidentMapper.toResponse(incident);
    }

    /**
     * Asigna o reasigna una incidencia a un técnico de mantenimiento habilitado.
     *
     * <p>Solo el inspector responsable de la incidencia puede realizar la asignación. El usuario
     * seleccionado debe tener el rol {@link Role#ROLE_MAINTENANCE_TECHNICIAN} y estar habilitado.
     * La asignación inicial pasa la incidencia de {@link IncidentStatus#OPEN} a
     * {@link IncidentStatus#ASSIGNED}. En estado asignado o en curso, la reasignación conserva
     * el estado, la fecha de inicio, las actuaciones y sus autores.</p>
     *
     * <p>Cada cambio de técnico registra la fecha de la asignación vigente y publica un
     * {@link IncidentAssignedEvent} con el ID del inspector que realizó la operación.
     * Si se solicita el mismo técnico habilitado, devuelve la incidencia con sus fechas
     * vigentes y omite la publicación del evento.</p>
     *
     * @param id                                           ID de la incidencia que se quiere asignar
     * @param assignMaintenanceTechnicianToIncidentRequest solicitud con el ID del técnico de mantenimiento seleccionado
     * @param authenticatedInspectorEmail                  correo electrónico del inspector autenticado
     * @return representación pública de la incidencia con el técnico asignado
     * @throws IncidentNotFoundException                si no existe la incidencia indicada
     * @throws UserNotFoundException                    si no existe el inspector autenticado o el técnico indicado
     * @throws IncidentAccessDeniedException            si el inspector no es el responsable de la incidencia
     * @throws InvalidIncidentStatusTransitionException si la incidencia está resuelta o cerrada
     * @throws UserIsNotMaintenanceTechnicianException  si el usuario no es un técnico habilitado
     */
    @Transactional
    public IncidentResponse assignMaintenanceTechnicianToIncident(
            long id,
            AssignMaintenanceTechnicianToIncidentRequest assignMaintenanceTechnicianToIncidentRequest,
            String authenticatedInspectorEmail
    ) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "No existe una incidencia con el ID " + id + "."
                ));

        User inspector = userRepository.findByEmail(authenticatedInspectorEmail)
                .orElseThrow(() -> new UserNotFoundException(
                        "Inspector autenticado no encontrado."
                ));

        if (!incident.getResponsibleInspector().getId().equals(inspector.getId())) {
            throw new IncidentAccessDeniedException(
                    "Solo el inspector responsable de la incidencia puede asignar o reasignar al técnico."
            );
        }

        if (incident.getStatus() == IncidentStatus.RESOLVED
                || incident.getStatus() == IncidentStatus.CLOSED) {
            throw new InvalidIncidentStatusTransitionException(
                    "No se puede cambiar el técnico de una incidencia resuelta o cerrada."
            );
        }

        User maintenanceTechnician = userRepository.findById(assignMaintenanceTechnicianToIncidentRequest.maintenanceTechnicianId())
                .orElseThrow(() -> new UserNotFoundException(
                        "No existe un usuario con el ID " + assignMaintenanceTechnicianToIncidentRequest.maintenanceTechnicianId() + "."
                ));

        // TODO: Usar MaintenanceTechnicianNotEligibleException para los errores de rol y de cuenta deshabilitada.
        if (maintenanceTechnician.getRole() != Role.ROLE_MAINTENANCE_TECHNICIAN) {
            throw new UserIsNotMaintenanceTechnicianException(
                    "El usuario indicado no tiene el rol de técnico de mantenimiento."
            );
        }

        if (!maintenanceTechnician.isEnabled()) {
            throw new UserIsNotMaintenanceTechnicianException(
                    "El técnico de mantenimiento indicado no está habilitado."
            );
        }

        boolean reassignment = incident.getStatus() != IncidentStatus.OPEN;

        if (reassignment) {
            if (maintenanceTechnician.getId().equals(incident.getAssignedTechnician().getId())) {
                return IncidentMapper.toResponse(incident);
            }

            incident.reassignTechnician(maintenanceTechnician);
        } else {
            incident.assignTechnician(maintenanceTechnician);
        }

        incidentRepository.flush();

        applicationEventPublisher.publishEvent(
                new IncidentAssignedEvent(
                        incident.getId(),
                        maintenanceTechnician.getId(),
                        inspector.getId(),
                        reassignment)
        );

        return IncidentMapper.toResponse(incident);
    }

    /**
     * Transfiere la gestión de una incidencia que todavía no está cerrada.
     *
     * <p>Conserva el comunicador original, el técnico, el estado y las actuaciones.
     * Tras un cambio efectivo, publica un {@link IncidentResponsibleInspectorReassignedEvent}
     * con el ID del administrador que realizó el traspaso.</p>
     *
     * @param id                              ID de la incidencia
     * @param inspectorId                     ID del inspector habilitado que asumirá la gestión
     * @param authenticatedAdministratorEmail correo electrónico del administrador autenticado
     * @return incidencia con el responsable vigente
     * @throws UserNotFoundException                    si no existe el administrador autenticado o el inspector
     * @throws IncidentAccessDeniedException            si el solicitante no tiene el rol de administrador
     * @throws IncidentNotFoundException                si no existe la incidencia
     * @throws InvalidIncidentStatusTransitionException si la incidencia está cerrada
     * @throws UserIsNotInspectorException              si el destinatario no tiene el rol de inspector
     * @throws InspectorDisabledException               si el inspector destinatario está deshabilitado
     */
    @Transactional
    public IncidentResponse reassignResponsibleInspector(
            long id,
            long inspectorId,
            String authenticatedAdministratorEmail
    ) {
        User administrator = userRepository.findByEmail(authenticatedAdministratorEmail)
                .orElseThrow(() -> new UserNotFoundException(
                        "Administrador autenticado no encontrado."
                ));

        if (administrator.getRole() != Role.ROLE_ADMINISTRATOR) {
            throw new IncidentAccessDeniedException(
                    "Solo un administrador puede cambiar el inspector responsable."
            );
        }

        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "No existe una incidencia con el ID " + id + "."
                ));

        if (incident.getStatus() == IncidentStatus.CLOSED) {
            throw new InvalidIncidentStatusTransitionException(
                    "No se puede cambiar el inspector responsable de una incidencia cerrada."
            );
        }

        User inspector = userRepository.findById(inspectorId)
                .orElseThrow(() -> new UserNotFoundException(
                        "No existe un usuario con el ID " + inspectorId + "."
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

        if (inspector.getId().equals(incident.getResponsibleInspector().getId())) {
            return IncidentMapper.toResponse(incident);
        }

        incident.reassignResponsibleInspector(inspector);
        incidentRepository.flush();

        applicationEventPublisher.publishEvent(
                new IncidentResponsibleInspectorReassignedEvent(
                        incident.getId(),
                        inspector.getId(),
                        administrator.getId()
                )
        );

        return IncidentMapper.toResponse(incident);
    }

    /**
     * Inicia la reparación de una incidencia asignada.
     *
     * <p>Solo el técnico de mantenimiento actualmente asignado puede iniciar la incidencia. La
     * operación cambia el estado de {@link IncidentStatus#ASSIGNED} a
     * {@link IncidentStatus#IN_PROGRESS} y registra su momento de inicio.</p>
     *
     * @param id                                      ID de la incidencia que se quiere iniciar
     * @param authenticatedMaintenanceTechnicianEmail correo electrónico del técnico autenticado
     * @return representación pública de la incidencia iniciada
     * @throws IncidentNotFoundException                           si no existe la incidencia indicada
     * @throws UserNotFoundException                               si no existe el técnico autenticado
     * @throws MaintenanceTechnicianNotAssignedToIncidentException si el técnico no está asignado
     *                                                             a la incidencia
     * @throws InvalidIncidentStatusTransitionException            si la incidencia no está asignada
     */
    @Transactional
    public IncidentResponse startIncident(
            long id,
            String authenticatedMaintenanceTechnicianEmail
    ) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "No existe una incidencia con el ID " + id + "."
                ));

        validateMaintenanceTechnicianAssignment(incident, authenticatedMaintenanceTechnicianEmail);

        if (incident.getStatus() != IncidentStatus.ASSIGNED) {
            throw new InvalidIncidentStatusTransitionException(
                    "Solo se puede iniciar una incidencia asignada."
            );
        }

        incident.start();
        incidentRepository.flush();

        return IncidentMapper.toResponse(incident);
    }

    /**
     * Registra una actuación de trabajo en una incidencia cuya reparación está en curso.
     *
     * <p>Solo el técnico de mantenimiento actualmente asignado puede registrar la actuación.
     * Tras validar el técnico y el estado, guarda la actuación con un código funcional ACT.
     * La incidencia conserva su estado.</p>
     *
     * @param id                                      ID de la incidencia sobre la que se registra el trabajo
     * @param recordIncidentActionRequest             solicitud con la descripción del trabajo realizado
     * @param authenticatedMaintenanceTechnicianEmail correo electrónico del técnico autenticado
     * @return representación pública de la actuación creada
     * @throws IncidentNotFoundException                           si no existe la incidencia indicada
     * @throws UserNotFoundException                               si no existe el técnico autenticado
     * @throws MaintenanceTechnicianNotAssignedToIncidentException si el técnico no está asignado
     *                                                             a la incidencia
     * @throws InvalidIncidentStatusTransitionException            si la incidencia no está en progreso
     */
    @Transactional
    public IncidentActionResponse recordWorkPerformed(
            long id,
            RecordIncidentActionRequest recordIncidentActionRequest,
            String authenticatedMaintenanceTechnicianEmail
    ) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "No existe una incidencia con el ID " + id + "."
                ));

        User maintenanceTechnician = validateMaintenanceTechnicianAssignment(
                incident,
                authenticatedMaintenanceTechnicianEmail
        );

        if (incident.getStatus() != IncidentStatus.IN_PROGRESS) {
            throw new InvalidIncidentStatusTransitionException(
                    "Solo se puede registrar una actuación en una incidencia en progreso."
            );
        }

        String incidentActionCode = functionalCodeGenerator.generate(
                "ACT",
                incidentActionRepository::existsByIncidentActionCode
        );

        IncidentAction incidentAction = incidentActionRepository.save(
                new IncidentAction(
                        incidentActionCode,
                        incident,
                        recordIncidentActionRequest.workPerformed(),
                        maintenanceTechnician
                )
        );
        incidentActionRepository.flush();

        return IncidentActionMapper.toResponse(incidentAction);
    }

    /**
     * Marca como resuelta una incidencia cuya reparación ha terminado.
     *
     * <p>El técnico asignado puede resolver una incidencia en {@link IncidentStatus#IN_PROGRESS}
     * si tiene al menos una actuación de trabajo registrada. Si hay un rechazo vigente, debe existir
     * una actuación de trabajo posterior a ese rechazo. Al resolverla, se registra la nueva fecha de
     * resolución y se limpian los datos del rechazo vigente. La entrada REJ se conserva en el historial.</p>
     *
     * @param id                                      ID de la incidencia que se quiere resolver
     * @param authenticatedMaintenanceTechnicianEmail correo electrónico del técnico autenticado
     * @return representación pública de la incidencia resuelta
     * @throws IncidentNotFoundException                           si no existe la incidencia indicada
     * @throws UserNotFoundException                               si no existe el técnico autenticado
     * @throws MaintenanceTechnicianNotAssignedToIncidentException si el técnico no está asignado
     *                                                             a la incidencia
     * @throws InvalidIncidentStatusTransitionException            si la incidencia no está en progreso
     * @throws IncidentActionRequiredException                     si falta una actuación para la primera
     *                                                             resolución o una posterior al rechazo
     */
    @Transactional
    public IncidentResponse resolveIncident(
            long id,
            String authenticatedMaintenanceTechnicianEmail
    ) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "No existe una incidencia con el ID " + id + "."
                ));

        validateMaintenanceTechnicianAssignment(
                incident,
                authenticatedMaintenanceTechnicianEmail
        );

        if (incident.getStatus() != IncidentStatus.IN_PROGRESS) {
            throw new InvalidIncidentStatusTransitionException(
                    "Solo se puede resolver una incidencia en progreso."
            );
        }

        Instant rejectedAt = incident.getResolutionRejectedAt();

        if (rejectedAt == null
                && !incidentActionRepository.existsByIncidentIdAndType(id, IncidentActionType.WORK_PERFORMED)) {
            throw new IncidentActionRequiredException(
                    "Debe registrarse al menos una actuación antes de resolver la incidencia."
            );
        }

        if (rejectedAt != null
                && !incidentActionRepository.existsByIncidentIdAndTypeAndCreatedAtAfter(
                id, IncidentActionType.WORK_PERFORMED, rejectedAt
        )) {
            throw new IncidentActionRequiredException(
                    "Debe registrarse una actuación posterior al rechazo antes de volver a resolver la incidencia."
            );
        }

        incident.resolve();
        incidentRepository.flush();

        return IncidentMapper.toResponse(incident);
    }

    /**
     * Rechaza la resolución de una incidencia a petición del inspector responsable.
     *
     * <p>La incidencia pasa de {@link IncidentStatus#RESOLVED} a {@link IncidentStatus#IN_PROGRESS}
     * y conserva el técnico asignado. Guarda el motivo, el inspector y la fecha en una entrada REJ
     * del historial en la misma transacción. Publica el mismo código REJ en el evento que se usa
     * para enviar el correo y el aviso de Telegram tras confirmar la transacción.</p>
     *
     * @param id                          ID de la incidencia
     * @param rejectIncidentReason        motivo del rechazo
     * @param authenticatedInspectorEmail correo electrónico del inspector autenticado
     * @return incidencia en progreso con el motivo y la fecha del rechazo vigente
     * @throws IncidentNotFoundException                si no existe la incidencia indicada
     * @throws UserNotFoundException                    si no existe el inspector autenticado
     * @throws IncidentAccessDeniedException            si el inspector no es el responsable de la incidencia
     * @throws InvalidIncidentStatusTransitionException si la incidencia no está resuelta
     */
    @Transactional
    public IncidentResponse rejectIncidentResolution(
            long id,
            String rejectIncidentReason,
            String authenticatedInspectorEmail
    ) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "No existe una incidencia con el ID " + id + "."
                ));

        validateResponsibleInspector(incident, authenticatedInspectorEmail);

        if (incident.getStatus() != IncidentStatus.RESOLVED) {
            throw new InvalidIncidentStatusTransitionException(
                    "Solo se puede rechazar la resolución de una incidencia resuelta."
            );
        }

        incident.rejectResolution(rejectIncidentReason);

        String rejectionActionCode = functionalCodeGenerator.generate(
                "REJ",
                incidentActionRepository::existsByIncidentActionCode
        );

        incidentActionRepository.save(
                IncidentAction.resolutionRejected(
                        rejectionActionCode,
                        incident,
                        rejectIncidentReason,
                        incident.getResponsibleInspector(),
                        incident.getResolutionRejectedAt()
                )
        );

        incidentRepository.flush();

        applicationEventPublisher.publishEvent(
                new IncidentResolutionRejectedEvent(
                        incident.getIncidentCode(),
                        rejectionActionCode,
                        incident.getAssignedTechnician().getId(),
                        incident.getResolutionRejectedReason()
                )
        );

        return IncidentMapper.toResponse(incident);
    }

    /**
     * Cierra una incidencia resuelta a petición de su inspector responsable.
     *
     * <p>Solo el inspector responsable puede cerrar la incidencia. La operación exige que esté
     * resuelta y cambia su estado de {@link IncidentStatus#RESOLVED} a
     * {@link IncidentStatus#CLOSED}.</p>
     *
     * @param id                          ID de la incidencia que se quiere cerrar
     * @param authenticatedInspectorEmail correo electrónico del inspector autenticado
     * @return representación pública de la incidencia cerrada
     * @throws IncidentNotFoundException                si no existe la incidencia indicada
     * @throws UserNotFoundException                    si no existe el inspector autenticado
     * @throws IncidentAccessDeniedException            si el inspector no es el responsable de la incidencia
     * @throws InvalidIncidentStatusTransitionException si la incidencia no está resuelta
     */
    @Transactional
    public IncidentResponse closeIncident(
            long id,
            String authenticatedInspectorEmail
    ) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "No existe una incidencia con el ID " + id + "."
                ));

        validateResponsibleInspector(incident, authenticatedInspectorEmail);

        if (incident.getStatus() != IncidentStatus.RESOLVED) {
            throw new InvalidIncidentStatusTransitionException(
                    "Solo se puede cerrar una incidencia resuelta."
            );
        }

        incident.close();
        incidentRepository.flush();

        return IncidentMapper.toResponse(incident);
    }

    // TODO: Reutilizar toIncidentPageResponse en los listados de incidencias que repiten la conversión.
    @Contract("_ -> new")
    private @NonNull PageResponse<IncidentResponse> toIncidentPageResponse(@NonNull Page<Incident> incidents) {
        return new PageResponse<>(
                incidents.getContent()
                        .stream()
                        .map(IncidentMapper::toResponse)
                        .toList(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages()
        );
    }

    /**
     * Comprueba que el usuario autenticado pueda consultar el detalle de la incidencia.
     *
     * <p>La consulta está permitida para administración, para el inspector que comunicó la
     * incidencia, para el inspector responsable y para el técnico actualmente asignado.</p>
     *
     * @param incident               incidencia cuyo detalle se quiere consultar
     * @param authenticatedUserEmail correo electrónico del usuario autenticado
     * @throws UserNotFoundException         si no existe el usuario identificado por el token
     * @throws IncidentAccessDeniedException si el usuario no puede consultar la incidencia
     */
    private void validateUserCanViewIncident(
            Incident incident,
            String authenticatedUserEmail
    ) {
        User authenticatedUser = userRepository.findByEmail(authenticatedUserEmail)
                .orElseThrow(() -> new UserNotFoundException(
                        "Usuario autenticado no encontrado."
                ));

        if (authenticatedUser.getRole() == Role.ROLE_ADMINISTRATOR) {
            return;
        }

        boolean isInspectorRelatedToIncident =
                authenticatedUser.getRole() == Role.ROLE_INSPECTOR
                        && (incident.getReportedByInspector().getId().equals(authenticatedUser.getId())
                        || incident.getResponsibleInspector().getId().equals(authenticatedUser.getId()));

        boolean isAssignedMaintenanceTechnician =
                authenticatedUser.getRole() == Role.ROLE_MAINTENANCE_TECHNICIAN
                        && incident.getAssignedTechnician() != null
                        && incident.getAssignedTechnician().getId().equals(authenticatedUser.getId());

        if (!isInspectorRelatedToIncident && !isAssignedMaintenanceTechnician) {
            throw new IncidentAccessDeniedException(
                    "El usuario autenticado no puede consultar esta incidencia."
            );
        }
    }

    /**
     * Comprueba que el técnico autenticado sea el actualmente asignado a la incidencia.
     *
     * @param incident                                incidencia sobre la que se solicita una operación de reparación
     * @param authenticatedMaintenanceTechnicianEmail correo electrónico del técnico autenticado
     * @return técnico de mantenimiento autenticado y validado
     * @throws UserNotFoundException                               si no existe el técnico identificado por el token
     * @throws MaintenanceTechnicianNotAssignedToIncidentException si la incidencia no está
     *                                                             asignada al técnico
     */
    private @NonNull User validateMaintenanceTechnicianAssignment(
            @NonNull Incident incident,
            String authenticatedMaintenanceTechnicianEmail
    ) {
        User authenticatedMaintenanceTechnician = userRepository.findByEmail(authenticatedMaintenanceTechnicianEmail)
                .orElseThrow(() -> new UserNotFoundException(
                        "Técnico de mantenimiento no encontrado."
                ));

        if (
                incident.getAssignedTechnician() == null
                        || !incident.getAssignedTechnician().getId().equals(authenticatedMaintenanceTechnician.getId())
        ) {
            throw new MaintenanceTechnicianNotAssignedToIncidentException(
                    "La incidencia no está asignada al técnico de mantenimiento autenticado."
            );
        }

        return authenticatedMaintenanceTechnician;
    }

    /**
     * Comprueba que el inspector autenticado sea el responsable de la incidencia.
     *
     * @param incident                    incidencia cuya gestión se solicita
     * @param authenticatedInspectorEmail correo electrónico del inspector autenticado
     * @throws UserNotFoundException         si no existe el inspector identificado por el token
     * @throws IncidentAccessDeniedException si el inspector no es el responsable de la incidencia
     */
    private void validateResponsibleInspector(
            @NonNull Incident incident,
            String authenticatedInspectorEmail
    ) {
        User authenticatedInspector = userRepository.findByEmail(authenticatedInspectorEmail)
                .orElseThrow(() -> new UserNotFoundException(
                        "Inspector autenticado no encontrado."
                ));

        if (!incident.getResponsibleInspector().getId()
                .equals(authenticatedInspector.getId())
        ) {
            throw new IncidentAccessDeniedException(
                    "Solo el inspector responsable de la incidencia puede realizar esta operación."
            );
        }
    }
}
