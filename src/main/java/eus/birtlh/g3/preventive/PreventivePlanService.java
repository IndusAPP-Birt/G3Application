package eus.birtlh.g3.preventive;

import eus.birtlh.g3.common.FunctionalCodeGenerator;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.preventive.dto.plan.CreatePreventivePlanRequest;
import eus.birtlh.g3.preventive.dto.plan.UpdatePreventivePlanRequest;
import eus.birtlh.g3.preventive.dto.plan.PreventivePlanResponse;
import eus.birtlh.g3.preventive.exception.plan.PreventivePlanNotFoundException;
import eus.birtlh.g3.preventive.mapper.PreventivePlanMapper;
import eus.birtlh.g3.preventive.repository.PreventivePlanRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestiona las consultas, el alta y la actualización de los planes preventivos.
 */
@Service
@RequiredArgsConstructor
public class PreventivePlanService {

    private final PreventivePlanRepository preventivePlanRepository;
    private final FunctionalCodeGenerator functionalCodeGenerator;

    /**
     * Obtiene una página de plantillas preventivas.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de plantillas por página
     * @return página de plantillas preventivas, que puede estar vacía
     */
    // TODO: Extraer la conversión repetida de páginas a PageResponse.
    @Transactional(readOnly = true)
    public PageResponse<PreventivePlanResponse> getAllPreventivePlans(int page, int size) {
        Page<PreventivePlan> preventivePlans = preventivePlanRepository.findAll(
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventivePlans.getContent()
                        .stream()
                        .map(PreventivePlanMapper::toResponse)
                        .toList(),
                preventivePlans.getNumber(),
                preventivePlans.getSize(),
                preventivePlans.getTotalElements(),
                preventivePlans.getTotalPages()
        );
    }

    /**
     * Obtiene una plantilla preventiva por su ID.
     *
     * @param id ID de la plantilla preventiva solicitada
     * @return datos del plan encontrado
     * @throws PreventivePlanNotFoundException si no existe una plantilla con el ID
     *                                         indicado
     */
    @Transactional(readOnly = true)
    public PreventivePlanResponse getPreventivePlanById(Long id) {
        PreventivePlan preventivePlan = preventivePlanRepository.findById(id)
                .orElseThrow(() -> new PreventivePlanNotFoundException(
                        "No existe un plan preventivo con el ID " + id + "."
                ));

        return PreventivePlanMapper.toResponse(preventivePlan);
    }

    /**
     * Obtiene una página de planes preventivos cuyo código funcional contiene el texto indicado.
     *
     * <p>La búsqueda usa el texto recibido sin distinguir entre mayúsculas y minúsculas.
     * Los resultados se ordenan por ID descendente.</p>
     *
     * @param page               número de página. La primera página es la 0.
     * @param size               número de planes preventivos por página
     * @param preventivePlanCode texto de búsqueda del código funcional
     * @return página de planes preventivos coincidentes, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventivePlanResponse> getPreventivePlansByCode(
            int page,
            int size,
            String preventivePlanCode
    ) {
        Page<PreventivePlan> preventivePlans = preventivePlanRepository.findByPreventivePlanCodeContainingIgnoreCase(
                preventivePlanCode,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventivePlans.getContent()
                        .stream()
                        .map(PreventivePlanMapper::toResponse)
                        .toList(),
                preventivePlans.getNumber(),
                preventivePlans.getSize(),
                preventivePlans.getTotalElements(),
                preventivePlans.getTotalPages()
        );
    }

    /**
     * Obtiene una página de plantillas preventivas según su disponibilidad para nuevas
     * asignaciones.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page   número de página. La primera página es la 0.
     * @param size   número de plantillas por página
     * @param active {@code true} para las plantillas activas; {@code false} para las inactivas
     * @return página de plantillas con el estado solicitado, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventivePlanResponse> getPreventivePlansByActive(
            int page,
            int size,
            boolean active
    ) {
        Page<PreventivePlan> preventivePlans = preventivePlanRepository.findByActive(
                active,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventivePlans.getContent()
                        .stream()
                        .map(PreventivePlanMapper::toResponse)
                        .toList(),
                preventivePlans.getNumber(),
                preventivePlans.getSize(),
                preventivePlans.getTotalElements(),
                preventivePlans.getTotalPages()
        );
    }

    /**
     * Obtiene una página de plantillas preventivas cuyo nombre contiene el texto indicado.
     *
     * <p>Se eliminan los espacios iniciales y finales del texto de búsqueda. La búsqueda no
     * distingue entre mayúsculas y minúsculas. Los resultados se ordenan por ID descendente.</p>
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de plantillas por página
     * @param name texto parcial con el que filtrar el nombre
     * @return página de plantillas coincidentes, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<PreventivePlanResponse> getPreventivePlansByName(
            int page,
            int size,
            @NonNull String name
    ) {
        Page<PreventivePlan> preventivePlans = preventivePlanRepository.findByNameContainingIgnoreCase(
                name.strip(),
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
        );

        return new PageResponse<>(
                preventivePlans.getContent()
                        .stream()
                        .map(PreventivePlanMapper::toResponse)
                        .toList(),
                preventivePlans.getNumber(),
                preventivePlans.getSize(),
                preventivePlans.getTotalElements(),
                preventivePlans.getTotalPages()
        );
    }

    /**
     * Genera el código funcional y crea una plantilla preventiva independiente de los activos.
     *
     * @param createPreventivePlanRequest datos validados y normalizados de la plantilla que se desea crear
     * @return datos del plan creado
     */
    @Transactional
    public PreventivePlanResponse createPreventivePlan(@NonNull CreatePreventivePlanRequest createPreventivePlanRequest) {
        String preventivePlanCode = functionalCodeGenerator.generate(
                "PLN",
                preventivePlanRepository::existsByPreventivePlanCode
        );

        PreventivePlan preventivePlan = preventivePlanRepository.save(
                new PreventivePlan(
                        preventivePlanCode,
                        createPreventivePlanRequest.name(),
                        createPreventivePlanRequest.description()
                )
        );

        return PreventivePlanMapper.toResponse(preventivePlan);
    }

    /**
     * Actualiza completamente una plantilla preventiva existente.
     *
     * <p>Actualiza su nombre, acciones descritas y disponibilidad para nuevas asignaciones.
     * Un plan inactivo queda excluido de la generación de preventivos.</p>
     *
     * @param id                          ID de la plantilla preventiva que se desea actualizar
     * @param updatePreventivePlanRequest datos validados y normalizados con los que actualizar la plantilla
     * @return datos del plan actualizado
     * @throws PreventivePlanNotFoundException si no existe una plantilla con el ID
     *                                         indicado
     */
    @Transactional
    public PreventivePlanResponse updatePreventivePlan(Long id, @NonNull UpdatePreventivePlanRequest updatePreventivePlanRequest) {
        PreventivePlan preventivePlan = preventivePlanRepository.findById(id)
                .orElseThrow(() -> new PreventivePlanNotFoundException(
                        "No existe un plan preventivo con el ID " + id + "."
                ));

        preventivePlan.changeName(updatePreventivePlanRequest.name());
        preventivePlan.changeDescription(updatePreventivePlanRequest.description());

        if (updatePreventivePlanRequest.active()) {
            preventivePlan.activate();
        } else {
            preventivePlan.deactivate();
        }

        return PreventivePlanMapper.toResponse(preventivePlan);
    }
}
