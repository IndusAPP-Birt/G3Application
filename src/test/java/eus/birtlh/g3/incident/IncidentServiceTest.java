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
import eus.birtlh.g3.incident.repository.IncidentActionRepository;
import eus.birtlh.g3.incident.repository.IncidentRepository;
import eus.birtlh.g3.machine.Machine;
import eus.birtlh.g3.machine.MachineStatus;
import eus.birtlh.g3.preventive.Preventive;
import eus.birtlh.g3.preventive.PreventivePlan;
import eus.birtlh.g3.preventive.PreventivePlanAssignment;
import eus.birtlh.g3.preventive.PreventiveStatus;
import eus.birtlh.g3.preventive.exceptions.assignment.InspectorDisabledException;
import eus.birtlh.g3.preventive.exceptions.assignment.InspectorNotAssignedToPreventiveException;
import eus.birtlh.g3.preventive.exceptions.execution.InvalidPreventiveStatusTransitionException;
import eus.birtlh.g3.preventive.exceptions.execution.PreventiveNotFoundException;
import eus.birtlh.g3.preventive.exceptions.execution.UserIsNotInspectorException;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.exception.UserNotFoundException;
import eus.birtlh.g3.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    private static final long ID = 1L;
    private static final long ID_PREVENTIVO = 10L;
    private static final long ID_ACTUACION = 40L;
    private static final String INC = "INC0000001";
    private static final String ACT = "ACT0000001";
    private static final String REJ = "REJ0000001";
    private static final String DESCRIPCION = "La bomba pierde presión.";
    private static final String TRABAJO = "Se revisó la válvula.";
    private static final String MOTIVO = "La pérdida de presión continúa.";
    private static final String CORREO_INEXISTENTE = "desconocido@example.com";
    private static final Instant FECHA_RECHAZO = Instant.parse("2026-01-15T12:00:00Z");
    private static final int PAGINA = 1;
    private static final int TAMANO = 2;
    private static final PageRequest SOLICITUD = PageRequest.of(PAGINA, TAMANO, Sort.by("id").descending());
    private static final CreateIncidentRequest ALTA = new CreateIncidentRequest(DESCRIPCION, IncidentSeverity.HIGH);
    private static final RecordIncidentActionRequest ACTUACION = new RecordIncidentActionRequest(TRABAJO);

    @Mock
    private IncidentRepository incidentRepository;
    @Mock
    private PreventiveRepository preventiveRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @Mock
    private IncidentActionRepository actionRepository;
    @Mock
    private FunctionalCodeGenerator codeGenerator;

    private IncidentService service;
    private Preventive preventivo;
    private Incident incidencia;
    private User responsable;
    private User tecnico;

    @BeforeEach
    void prepararServicio() {
        service = new IncidentService(
                incidentRepository, preventiveRepository, userRepository, eventPublisher, actionRepository, codeGenerator
        );
        preventivo = preventivo();
        responsable = usuario(Persona.RESPONSABLE);
        tecnico = usuario(Persona.TECNICO);
        incidencia = conId(new Incident(INC, preventivo, DESCRIPCION, IncidentSeverity.HIGH, usuario(Persona.COMUNICADOR)), ID);
        incidencia.reassignResponsibleInspector(responsable);
    }

    @Test
    @DisplayName("El servicio devuelve los catálogos de estados y gravedades")
    void obtenerCatalogos_devuelveLosEstadosYGravedadesDefinidos() {
        assertThat(service.getAllStatuses()).containsExactly(
                new CatalogOptionResponse("OPEN", "Abierta"),
                new CatalogOptionResponse("ASSIGNED", "Asignada"),
                new CatalogOptionResponse("IN_PROGRESS", "En progreso"),
                new CatalogOptionResponse("RESOLVED", "Resuelta"),
                new CatalogOptionResponse("CLOSED", "Cerrada")
        );
        assertThat(service.getAllSeverities()).containsExactly(
                new CatalogOptionResponse("LOW", "Baja"),
                new CatalogOptionResponse("MEDIUM", "Media"),
                new CatalogOptionResponse("HIGH", "Alta"),
                new CatalogOptionResponse("CRITICAL", "Crítica")
        );
    }

    @Test
    @DisplayName("El listado solicita ID descendente y conserva los metadatos")
    void listarIncidencias_solicitaIdDescendenteYConservaLosMetadatos() {
        when(incidentRepository.findAll(SOLICITUD)).thenReturn(pagina(incidencia));

        comprobarPaginaDeIncidencias(service.getAllIncidents(PAGINA, TAMANO));
    }

    @Test
    @DisplayName("La búsqueda de incidencias recorta el texto y conserva los metadatos")
    void buscarIncidenciasPorCodigo_recortaElTextoYConservaLaPaginacion() {
        when(incidentRepository.findByIncidentCodeContainingIgnoreCase("inc000", SOLICITUD)).thenReturn(pagina(incidencia));

        comprobarPaginaDeIncidencias(service.getIncidentsByCode(PAGINA, TAMANO, " inc000 "));
    }

    @Test
    @DisplayName("El detalle devuelve el historial que el repositorio ordena cronológicamente")
    void consultarIncidenciaPorId_devuelveElDetalleConElHistorialCronologico() {
        cargarIncidencia();
        autenticar(Persona.ADMINISTRADOR);
        IncidentAction trabajo = actuacion();
        IncidentAction rechazo = conId(IncidentAction.resolutionRejected(REJ, incidencia, MOTIVO, responsable, FECHA_RECHAZO), 41L);
        when(actionRepository.findByIncidentIdOrderByCreatedAtAsc(ID)).thenReturn(List.of(trabajo, rechazo));

        IncidentDetailResponse detalle = service.getIncidentById(ID, Persona.ADMINISTRADOR.correo);

        assertThat(detalle.incidentCode()).isEqualTo(INC);
        assertThat(detalle.incidentActions()).extracting(IncidentActionResponse::incidentActionCode)
                .containsExactly(ACT, REJ);
    }

    @Test
    @DisplayName("El detalle de actuación exige que la entrada pertenezca a la incidencia")
    void consultarActuacionPorId_exigeQuePertenezcaALaIncidencia() {
        cargarIncidencia();
        autenticar(Persona.ADMINISTRADOR);
        when(actionRepository.findByIdAndIncidentId(ID_ACTUACION, ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getIncidentActionById(ID, ID_ACTUACION, Persona.ADMINISTRADOR.correo))
                .isInstanceOf(IncidentActionNotFoundException.class)
                .hasMessage("No existe una actuación con el ID 40 en la incidencia con el ID 1.");
    }

    @ParameterizedTest(name = "{0}, acceso {1}")
    @CsvSource({"ADMINISTRADOR, true", "COMUNICADOR, true", "RESPONSABLE, true", "TECNICO, true",
            "OTRO_INSPECTOR, false", "OTRO_TECNICO, false"})
    @DisplayName("El detalle y las actuaciones comparten las reglas de lectura de la incidencia")
    void consultarDetalleYActuacion_aplicaLosPermisosDeLecturaDeLaIncidencia(Persona persona, boolean puedeConsultar) {
        incidencia.assignTechnician(tecnico);
        cargarIncidencia();
        autenticar(persona);

        if (puedeConsultar) {
            IncidentAction entrada = actuacion();
            when(actionRepository.findByIncidentIdOrderByCreatedAtAsc(ID)).thenReturn(List.of());
            when(actionRepository.findByIdAndIncidentId(ID_ACTUACION, ID)).thenReturn(Optional.of(entrada));
            assertThat(service.getIncidentById(ID, persona.correo).id()).isEqualTo(ID);
            assertThat(service.getIncidentActionById(ID, ID_ACTUACION, persona.correo).id()).isEqualTo(ID_ACTUACION);
        } else {
            assertThatThrownBy(() -> service.getIncidentById(ID, persona.correo))
                    .isInstanceOf(IncidentAccessDeniedException.class);
            assertThatThrownBy(() -> service.getIncidentActionById(ID, ID_ACTUACION, persona.correo))
                    .isInstanceOf(IncidentAccessDeniedException.class);
            verifyNoInteractions(actionRepository);
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("El detalle y la actuación fallan si falta la incidencia o la cuenta autenticada")
    void consultarDetalleYActuacion_fallaSiNoExisteLaIncidenciaOLaCuentaAutenticada(boolean existeIncidencia) {
        Class<? extends RuntimeException> error = IncidentNotFoundException.class;
        if (existeIncidencia) {
            cargarIncidencia();
            when(userRepository.findByEmail(CORREO_INEXISTENTE)).thenReturn(Optional.empty());
            error = UserNotFoundException.class;
        } else {
            when(incidentRepository.findById(ID)).thenReturn(Optional.empty());
        }

        assertThatThrownBy(() -> service.getIncidentById(ID, CORREO_INEXISTENTE)).isInstanceOf(error);
        assertThatThrownBy(() -> service.getIncidentActionById(ID, ID_ACTUACION, CORREO_INEXISTENTE)).isInstanceOf(error);
        verifyNoInteractions(actionRepository);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = Persona.class, names = {"ADMINISTRADOR", "RESPONSABLE", "TECNICO"})
    @DisplayName("La búsqueda de actuaciones recorta el texto y consulta según el rol")
    void buscarActuacionesPorCodigo_eligeLaConsultaDelRolYRecortaElTexto(Persona persona) {
        autenticar(persona);
        Page<IncidentAction> resultados = pagina(actuacion());
        if (persona == Persona.ADMINISTRADOR) {
            when(actionRepository.findByIncidentActionCodeContainingIgnoreCase("act000", SOLICITUD)).thenReturn(resultados);
        } else if (persona == Persona.RESPONSABLE) {
            when(actionRepository.findVisibleToInspectorByCode(persona.id, "act000", SOLICITUD)).thenReturn(resultados);
        } else {
            when(actionRepository.findByIncidentAssignedTechnicianIdAndIncidentActionCodeContainingIgnoreCase(
                    persona.id, "act000", SOLICITUD)).thenReturn(resultados);
        }

        PageResponse<IncidentActionResponse> respuesta = service.getIncidentActionsByCode(PAGINA, TAMANO, " act000 ", persona.correo);

        assertThat(respuesta.content()).extracting(IncidentActionResponse::incidentActionCode).containsExactly(ACT);
        comprobarMetadatos(respuesta);
    }

    @Test
    @DisplayName("La búsqueda devuelve una página vacía y total cero si no hay entradas visibles")
    void buscarActuacionesPorCodigo_devuelveUnaPaginaVaciaSinCoincidenciasVisibles() {
        autenticar(Persona.RESPONSABLE);
        when(actionRepository.findVisibleToInspectorByCode(Persona.RESPONSABLE.id, "rej000", SOLICITUD))
                .thenReturn(Page.empty(SOLICITUD));

        PageResponse<IncidentActionResponse> respuesta =
                service.getIncidentActionsByCode(PAGINA, TAMANO, "rej000", Persona.RESPONSABLE.correo);

        assertThat(respuesta.content()).isEmpty();
        assertThat(respuesta.page()).isEqualTo(PAGINA);
        assertThat(respuesta.size()).isEqualTo(TAMANO);
        assertThat(respuesta.totalElements()).isZero();
        assertThat(respuesta.totalPages()).isZero();
    }

    @Test
    @DisplayName("La búsqueda de actuaciones falla si no existe la cuenta autenticada")
    void buscarActuacionesPorCodigo_fallaSiNoExisteLaCuentaAutenticada() {
        when(userRepository.findByEmail(CORREO_INEXISTENTE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getIncidentActionsByCode(PAGINA, TAMANO, "ACT", CORREO_INEXISTENTE))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("Usuario autenticado no encontrado.");
        verifyNoInteractions(actionRepository);
    }

    @Test
    @DisplayName("El listado por preventivo comprueba su existencia y solicita ID descendente")
    void listarIncidenciasDeUnPreventivo_compruebaQueExisteYUsaIdDescendente() {
        when(preventiveRepository.existsById(ID_PREVENTIVO)).thenReturn(true);
        when(incidentRepository.findAllByPreventiveId(ID_PREVENTIVO, SOLICITUD)).thenReturn(pagina(incidencia));

        comprobarPaginaDeIncidencias(service.getIncidentsByPreventiveId(PAGINA, TAMANO, ID_PREVENTIVO));
    }

    @Test
    @DisplayName("Un preventivo inexistente impide consultar sus incidencias")
    void listarIncidenciasDeUnPreventivo_fallaSiElPreventivoNoExiste() {
        when(preventiveRepository.existsById(ID_PREVENTIVO)).thenReturn(false);

        assertThatThrownBy(() -> service.getIncidentsByPreventiveId(PAGINA, TAMANO, ID_PREVENTIVO))
                .isInstanceOf(PreventiveNotFoundException.class);
        verifyNoInteractions(incidentRepository);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(AmbitoPersonal.class)
    @DisplayName("Cada listado personal usa el correo de su ámbito y aplica solo el filtro solicitado")
    void consultarListadosPersonales_usaElSujetoDelJwtYElFiltroDeLaRuta(AmbitoPersonal ambito) {
        Page<Incident> resultados = pagina(incidencia);
        String fragmento = "inc000";
        String entrada = " " + fragmento + " ";
        IncidentStatus estado = IncidentStatus.IN_PROGRESS;
        IncidentSeverity gravedad = IncidentSeverity.HIGH;

        if (ambito == AmbitoPersonal.ASIGNADAS) {
            String correo = Persona.TECNICO.correo;
            when(incidentRepository.findByAssignedTechnicianEmail(correo, SOLICITUD)).thenReturn(resultados);
            when(incidentRepository.findByAssignedTechnicianEmailAndIncidentCodeContainingIgnoreCase(correo, fragmento, SOLICITUD))
                    .thenReturn(resultados);
            when(incidentRepository.findByAssignedTechnicianEmailAndStatus(correo, estado, SOLICITUD)).thenReturn(resultados);
            when(incidentRepository.findByAssignedTechnicianEmailAndSeverity(correo, gravedad, SOLICITUD)).thenReturn(resultados);
            comprobarPaginaDeIncidencias(service.getIncidentsByAssignedTechnicianEmail(PAGINA, TAMANO, correo, null));
            comprobarPaginaDeIncidencias(service.getIncidentsByAssignedTechnicianEmail(PAGINA, TAMANO, correo, entrada));
            comprobarPaginaDeIncidencias(service.getAssignedIncidentsByStatus(PAGINA, TAMANO, correo, estado));
            comprobarPaginaDeIncidencias(service.getAssignedIncidentsBySeverity(PAGINA, TAMANO, correo, gravedad));
        } else if (ambito == AmbitoPersonal.COMUNICADAS) {
            String correo = Persona.COMUNICADOR.correo;
            when(incidentRepository.findByReportedByInspectorEmail(correo, SOLICITUD)).thenReturn(resultados);
            when(incidentRepository.findByReportedByInspectorEmailAndIncidentCodeContainingIgnoreCase(correo, fragmento, SOLICITUD))
                    .thenReturn(resultados);
            when(incidentRepository.findByReportedByInspectorEmailAndStatus(correo, estado, SOLICITUD)).thenReturn(resultados);
            when(incidentRepository.findByReportedByInspectorEmailAndSeverity(correo, gravedad, SOLICITUD)).thenReturn(resultados);
            comprobarPaginaDeIncidencias(service.getIncidentsByReportedByInspectorEmail(PAGINA, TAMANO, correo, null));
            comprobarPaginaDeIncidencias(service.getIncidentsByReportedByInspectorEmail(PAGINA, TAMANO, correo, entrada));
            comprobarPaginaDeIncidencias(service.getReportedIncidentsByStatus(PAGINA, TAMANO, correo, estado));
            comprobarPaginaDeIncidencias(service.getReportedIncidentsBySeverity(PAGINA, TAMANO, correo, gravedad));
        } else {
            String correo = Persona.RESPONSABLE.correo;
            when(incidentRepository.findByResponsibleInspectorEmail(correo, SOLICITUD)).thenReturn(resultados);
            when(incidentRepository.findByResponsibleInspectorEmailAndIncidentCodeContainingIgnoreCase(correo, fragmento, SOLICITUD))
                    .thenReturn(resultados);
            when(incidentRepository.findByResponsibleInspectorEmailAndStatus(correo, estado, SOLICITUD)).thenReturn(resultados);
            when(incidentRepository.findByResponsibleInspectorEmailAndSeverity(correo, gravedad, SOLICITUD)).thenReturn(resultados);
            comprobarPaginaDeIncidencias(service.getIncidentsByResponsibleInspectorEmail(PAGINA, TAMANO, correo));
            comprobarPaginaDeIncidencias(service.getManagedIncidentsByCode(PAGINA, TAMANO, correo, entrada));
            comprobarPaginaDeIncidencias(service.getManagedIncidentsByStatus(PAGINA, TAMANO, correo, estado));
            comprobarPaginaDeIncidencias(service.getManagedIncidentsBySeverity(PAGINA, TAMANO, correo, gravedad));
        }
    }

    @Test
    @DisplayName("Los filtros administrativos trasladan el criterio y el orden al repositorio")
    void consultarFiltrosAdministrativos_usaElCriterioSolicitadoEIdDescendente() {
        Page<Incident> resultados = pagina(incidencia);
        when(incidentRepository.findByAssignedTechnicianId(Persona.TECNICO.id, SOLICITUD)).thenReturn(resultados);
        when(incidentRepository.findByReportedByInspectorId(Persona.COMUNICADOR.id, SOLICITUD)).thenReturn(resultados);
        when(incidentRepository.findByStatus(IncidentStatus.OPEN, SOLICITUD)).thenReturn(resultados);
        when(incidentRepository.findBySeverity(IncidentSeverity.HIGH, SOLICITUD)).thenReturn(resultados);

        comprobarPaginaDeIncidencias(service.getIncidentsByAssignedTechnicianId(PAGINA, TAMANO, Persona.TECNICO.id));
        comprobarPaginaDeIncidencias(service.getIncidentsByReportedByInspectorId(PAGINA, TAMANO, Persona.COMUNICADOR.id));
        comprobarPaginaDeIncidencias(service.getIncidentsByStatus(PAGINA, TAMANO, IncidentStatus.OPEN));
        comprobarPaginaDeIncidencias(service.getIncidentsBySeverity(PAGINA, TAMANO, IncidentSeverity.HIGH));
    }

    @Test
    @DisplayName("El inspector asignado comunica una incidencia en progreso con código INC")
    void comunicarIncidencia_generaElCodigoINCYConservaElPreventivoYElInspector() {
        when(preventiveRepository.findById(ID_PREVENTIVO)).thenReturn(Optional.of(preventivo));
        User inspector = autenticar(Persona.COMUNICADOR);
        when(preventivo.getAssignedInspector()).thenReturn(inspector);
        when(preventivo.getStatus()).thenReturn(PreventiveStatus.IN_PROGRESS);
        when(codeGenerator.generate(eq("INC"), any())).thenReturn(INC);
        when(incidentRepository.save(any(Incident.class))).thenAnswer(invocacion -> conId(invocacion.getArgument(0), ID));

        IncidentResponse respuesta = service.createIncident(ID_PREVENTIVO, ALTA, Persona.COMUNICADOR.correo);

        assertThat(respuesta.incidentCode()).isEqualTo(INC);
        assertThat(respuesta.preventive().id()).isEqualTo(ID_PREVENTIVO);
        assertThat(respuesta.reportedByInspector().id()).isEqualTo(Persona.COMUNICADOR.id);
        assertThat(respuesta.responsibleInspector()).isEqualTo(respuesta.reportedByInspector());
        assertThat(respuesta.status().code()).isEqualTo("OPEN");
        assertThat(respuesta.description()).isEqualTo(DESCRIPCION);
        assertThat(respuesta.severity().code()).isEqualTo("HIGH");
        assertThat(respuesta.assignedTechnician()).isNull();
        verify(incidentRepository).flush();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("El alta falla si no existe el preventivo o no se encuentra el inspector autenticado")
    void comunicarIncidencia_fallaSiNoExisteElPreventivoOElInspectorAutenticado(boolean existePreventivo) {
        when(preventiveRepository.findById(ID_PREVENTIVO)).thenReturn(existePreventivo ? Optional.of(preventivo) : Optional.empty());
        if (existePreventivo) {
            when(userRepository.findByEmail(CORREO_INEXISTENTE)).thenReturn(Optional.empty());
        }

        assertThatThrownBy(() -> service.createIncident(ID_PREVENTIVO, ALTA, CORREO_INEXISTENTE))
                .isInstanceOf(existePreventivo ? UserNotFoundException.class : PreventiveNotFoundException.class);
        verifyNoInteractions(incidentRepository, codeGenerator, eventPublisher);
    }

    @ParameterizedTest(name = "Inspector asignado {0}, preventivo {1}")
    @CsvSource({", IN_PROGRESS", "OTRO_INSPECTOR, IN_PROGRESS", "COMUNICADOR, PENDING",
            "COMUNICADOR, ASSIGNED", "COMUNICADOR, COMPLETED"})
    @DisplayName("El alta requiere que el preventivo esté en progreso y asignado al inspector")
    void comunicarIncidencia_rechazaUnPreventivoAjenoSinAsignarOFueraDeProgreso(Persona asignado, PreventiveStatus estado) {
        when(preventiveRepository.findById(ID_PREVENTIVO)).thenReturn(Optional.of(preventivo));
        autenticar(Persona.COMUNICADOR);
        User inspectorAsignado = asignado == null ? null : usuario(asignado);
        when(preventivo.getAssignedInspector()).thenReturn(inspectorAsignado);
        if (asignado == Persona.COMUNICADOR) {
            when(preventivo.getStatus()).thenReturn(estado);
        }

        assertThatThrownBy(() -> service.createIncident(ID_PREVENTIVO, ALTA, Persona.COMUNICADOR.correo))
                .isInstanceOf(asignado == Persona.COMUNICADOR ? InvalidPreventiveStatusTransitionException.class
                        : InspectorNotAssignedToPreventiveException.class);
        verifyNoInteractions(incidentRepository, codeGenerator, eventPublisher);
    }

    @Test
    @DisplayName("La primera asignación conserva al inspector responsable y publica el evento con su ID")
    void asignarTecnico_aUnaIncidenciaAbierta_registraLaAsignacionYPublicaElEvento() {
        cargarIncidencia();
        autenticar(Persona.RESPONSABLE);
        when(userRepository.findById(Persona.TECNICO.id)).thenReturn(Optional.of(tecnico));

        IncidentResponse asignada = asignar(Persona.TECNICO, Persona.RESPONSABLE);

        assertThat(asignada.status().code()).isEqualTo("ASSIGNED");
        assertThat(asignada.assignedTechnician().id()).isEqualTo(Persona.TECNICO.id);
        assertThat(asignada.assignedAt()).isNotNull();
        assertThat(asignada.startedAt()).isNull();
        verify(incidentRepository).flush();
        verify(eventPublisher).publishEvent(new IncidentAssignedEvent(ID, Persona.TECNICO.id, Persona.RESPONSABLE.id, false));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = IncidentStatus.class, names = {"ASSIGNED", "IN_PROGRESS"})
    @DisplayName("La reasignación cambia el técnico sin alterar el estado ni el inicio y publica el evento")
    void reasignarTecnico_enAsignadaOEnProgreso_conservaElEstadoYElInicioYPublicaElEvento(IncidentStatus estado) {
        incidencia.assignTechnician(tecnico);
        if (estado == IncidentStatus.IN_PROGRESS) {
            incidencia.start();
        }
        Instant inicio = incidencia.getStartedAt();
        Instant asignacionAnterior = Instant.parse("2000-01-01T00:00:00Z");
        ReflectionTestUtils.setField(incidencia, "assignedAt", asignacionAnterior);
        cargarIncidencia();
        autenticar(Persona.RESPONSABLE);
        User nuevoTecnico = usuario(Persona.OTRO_TECNICO);
        when(userRepository.findById(Persona.OTRO_TECNICO.id)).thenReturn(Optional.of(nuevoTecnico));

        IncidentResponse reasignada = asignar(Persona.OTRO_TECNICO, Persona.RESPONSABLE);

        assertThat(reasignada.status().code()).isEqualTo(estado.name());
        assertThat(reasignada.assignedTechnician().id()).isEqualTo(Persona.OTRO_TECNICO.id);
        assertThat(reasignada.assignedAt()).isAfter(asignacionAnterior);
        assertThat(reasignada.startedAt()).isEqualTo(inicio);
        verify(incidentRepository).flush();
        verify(eventPublisher).publishEvent(new IncidentAssignedEvent(ID, Persona.OTRO_TECNICO.id, Persona.RESPONSABLE.id, true));
    }

    @Test
    @DisplayName("La asignación repetida al mismo técnico conserva las fechas y omite el evento")
    void reasignarTecnico_alMismoTecnico_conservaLasFechasYOmiteElEvento() {
        iniciarParaPrueba();
        Instant asignacion = incidencia.getAssignedAt();
        Instant inicio = incidencia.getStartedAt();
        cargarIncidencia();
        autenticar(Persona.RESPONSABLE);
        when(userRepository.findById(Persona.TECNICO.id)).thenReturn(Optional.of(tecnico));

        IncidentResponse respuesta = asignar(Persona.TECNICO, Persona.RESPONSABLE);

        assertThat(respuesta.assignedAt()).isEqualTo(asignacion);
        assertThat(respuesta.startedAt()).isEqualTo(inicio);
        assertThat(respuesta.status().code()).isEqualTo("IN_PROGRESS");
        verify(incidentRepository, never()).flush();
        verifyNoInteractions(eventPublisher);
    }

    @ParameterizedTest(name = "{0}, {1}")
    @CsvSource({"COMUNICADOR, OPEN", "RESPONSABLE, RESOLVED", "RESPONSABLE, CLOSED"})
    @DisplayName("La asignación requiere al responsable y una incidencia sin resolver")
    void asignarTecnico_rechazaAlInspectorNoResponsableYLosEstadosResueltaYCerrada(Persona solicitante, IncidentStatus estado) {
        cargarIncidencia();
        autenticar(solicitante);
        ReflectionTestUtils.setField(incidencia, "status", estado);

        assertThatThrownBy(() -> asignar(Persona.OTRO_TECNICO, solicitante))
                .isInstanceOf(solicitante == Persona.RESPONSABLE ? InvalidIncidentStatusTransitionException.class
                        : IncidentAccessDeniedException.class);
        assertThat(incidencia.getStatus()).isEqualTo(estado);
        verify(userRepository, never()).findById(Persona.OTRO_TECNICO.id);
        verify(incidentRepository, never()).flush();
        verifyNoInteractions(eventPublisher);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(CondicionDestinatario.class)
    @DisplayName("La asignación rechaza un destinatario inexistente, deshabilitado o de otro rol")
    void asignarTecnico_rechazaUnUsuarioInexistenteDeshabilitadoODeOtroRol(CondicionDestinatario condicion) {
        cargarIncidencia();
        autenticar(Persona.RESPONSABLE);
        prepararDestinatario(Persona.OTRO_TECNICO, condicion);

        assertThatThrownBy(() -> asignar(Persona.OTRO_TECNICO, Persona.RESPONSABLE))
                .isInstanceOf(condicion == CondicionDestinatario.INEXISTENTE ? UserNotFoundException.class
                        : UserIsNotMaintenanceTechnicianException.class);
        assertThat(incidencia.getAssignedTechnician()).isNull();
        assertThat(incidencia.getStatus()).isEqualTo(IncidentStatus.OPEN);
        verify(incidentRepository, never()).flush();
        verifyNoInteractions(eventPublisher);
    }

    @Test
    @DisplayName("El administrador puede transferir una incidencia resuelta sin cambiar el comunicador ni el técnico")
    void traspasarResponsabilidad_admiteUnaIncidenciaResueltaYConservaElComunicadorYElTecnico() {
        iniciarParaPrueba();
        incidencia.resolve();
        Instant fechaResolucion = incidencia.getResolvedAt();
        cargarIncidencia();
        autenticar(Persona.ADMINISTRADOR);
        User nuevoResponsable = usuario(Persona.OTRO_INSPECTOR);
        when(userRepository.findById(Persona.OTRO_INSPECTOR.id)).thenReturn(Optional.of(nuevoResponsable));

        IncidentResponse transferida = traspasar(Persona.OTRO_INSPECTOR, Persona.ADMINISTRADOR);

        assertThat(transferida.responsibleInspector().id()).isEqualTo(Persona.OTRO_INSPECTOR.id);
        assertThat(transferida.reportedByInspector().id()).isEqualTo(Persona.COMUNICADOR.id);
        assertThat(transferida.assignedTechnician().id()).isEqualTo(Persona.TECNICO.id);
        assertThat(transferida.status().code()).isEqualTo("RESOLVED");
        assertThat(transferida.resolvedAt()).isEqualTo(fechaResolucion);
        verify(incidentRepository).flush();
        verify(eventPublisher).publishEvent(new IncidentResponsibleInspectorReassignedEvent(
                ID, Persona.OTRO_INSPECTOR.id, Persona.ADMINISTRADOR.id));
    }

    @Test
    @DisplayName("El traspaso al mismo inspector conserva el responsable y omite el evento")
    void traspasarResponsabilidad_alMismoInspector_omiteElEvento() {
        cargarIncidencia();
        autenticar(Persona.ADMINISTRADOR);
        when(userRepository.findById(Persona.RESPONSABLE.id)).thenReturn(Optional.of(responsable));

        assertThat(traspasar(Persona.RESPONSABLE, Persona.ADMINISTRADOR).responsibleInspector().id())
                .isEqualTo(Persona.RESPONSABLE.id);
        verify(incidentRepository, never()).flush();
        verifyNoInteractions(eventPublisher);
    }

    @ParameterizedTest(name = "{0}, {1}")
    @CsvSource({"RESPONSABLE, OPEN", "ADMINISTRADOR, CLOSED"})
    @DisplayName("Solo un administrador puede traspasar una incidencia que sigue abierta a gestión")
    void traspasarResponsabilidad_rechazaAlSolicitanteSinPermisoYLaIncidenciaCerrada(Persona solicitante, IncidentStatus estado) {
        autenticar(solicitante);
        if (solicitante == Persona.ADMINISTRADOR) {
            cargarIncidencia();
            incidencia.close();
        }

        assertThatThrownBy(() -> traspasar(Persona.OTRO_INSPECTOR, solicitante))
                .isInstanceOf(solicitante == Persona.ADMINISTRADOR ? InvalidIncidentStatusTransitionException.class
                        : IncidentAccessDeniedException.class);
        assertThat(incidencia.getStatus()).isEqualTo(estado);
        assertThat(incidencia.getResponsibleInspector()).isSameAs(responsable);
        verify(userRepository, never()).findById(Persona.OTRO_INSPECTOR.id);
        verify(incidentRepository, never()).flush();
        verifyNoInteractions(eventPublisher);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(CondicionDestinatario.class)
    @DisplayName("El traspaso requiere un inspector existente y habilitado")
    void traspasarResponsabilidad_rechazaUnInspectorInexistenteDeshabilitadoODeOtroRol(CondicionDestinatario condicion) {
        cargarIncidencia();
        autenticar(Persona.ADMINISTRADOR);
        prepararDestinatario(Persona.OTRO_INSPECTOR, condicion);
        Class<? extends RuntimeException> error = UserNotFoundException.class;
        if (condicion == CondicionDestinatario.DESHABILITADO) {
            error = InspectorDisabledException.class;
        } else if (condicion == CondicionDestinatario.OTRO_ROL) {
            error = UserIsNotInspectorException.class;
        }

        assertThatThrownBy(() -> traspasar(Persona.OTRO_INSPECTOR, Persona.ADMINISTRADOR)).isInstanceOf(error);
        assertThat(incidencia.getResponsibleInspector()).isSameAs(responsable);
        verify(incidentRepository, never()).flush();
        verifyNoInteractions(eventPublisher);
    }

    @Test
    @DisplayName("El técnico asignado inicia la reparación de una incidencia asignada")
    void iniciarIncidencia_pasaDeAsignadaAEnProgresoYRegistraLaFecha() {
        incidencia.assignTechnician(tecnico);
        cargarIncidencia();
        autenticar(Persona.TECNICO);

        IncidentResponse iniciada = service.startIncident(ID, Persona.TECNICO.correo);

        assertThat(iniciada.status().code()).isEqualTo("IN_PROGRESS");
        assertThat(iniciada.startedAt()).isNotNull();
        assertThat(iniciada.assignedTechnician().id()).isEqualTo(Persona.TECNICO.id);
        verify(incidentRepository).flush();
    }

    @Test
    @DisplayName("Una actuación registra el código ACT y su autor sin cambiar el estado en progreso")
    void registrarActuacion_guardaElCodigoACTYElTecnicoYConservaElEstadoEnProgreso() {
        iniciarParaPrueba();
        cargarIncidencia();
        autenticar(Persona.TECNICO);
        when(codeGenerator.generate(eq("ACT"), any())).thenReturn(ACT);
        when(actionRepository.save(any(IncidentAction.class))).thenAnswer(invocacion -> conId(invocacion.getArgument(0), ID_ACTUACION));

        IncidentActionResponse respuesta = service.recordWorkPerformed(ID, ACTUACION, Persona.TECNICO.correo);

        assertThat(respuesta.id()).isEqualTo(ID_ACTUACION);
        assertThat(respuesta.incidentId()).isEqualTo(ID);
        assertThat(respuesta.incidentActionCode()).isEqualTo(ACT);
        assertThat(respuesta.type()).isEqualTo(IncidentActionType.WORK_PERFORMED);
        assertThat(respuesta.workPerformed()).isEqualTo(TRABAJO);
        assertThat(respuesta.recordedBy().id()).isEqualTo(Persona.TECNICO.id);
        assertThat(incidencia.getStatus()).isEqualTo(IncidentStatus.IN_PROGRESS);
        verify(actionRepository).flush();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("Iniciar, registrar y resolver requieren ser el técnico asignado")
    void operarComoTecnico_rechazaUnTecnicoQueNoEstaAsignadoOLaIncidenciaSinTecnico(boolean tieneTecnico) {
        if (tieneTecnico) {
            iniciarParaPrueba();
        }
        cargarIncidencia();
        autenticar(Persona.OTRO_TECNICO);
        String correo = Persona.OTRO_TECNICO.correo;

        assertThatThrownBy(() -> service.startIncident(ID, correo))
                .isInstanceOf(MaintenanceTechnicianNotAssignedToIncidentException.class);
        assertThatThrownBy(() -> service.recordWorkPerformed(ID, ACTUACION, correo))
                .isInstanceOf(MaintenanceTechnicianNotAssignedToIncidentException.class);
        assertThatThrownBy(() -> service.resolveIncident(ID, correo))
                .isInstanceOf(MaintenanceTechnicianNotAssignedToIncidentException.class);
        verify(incidentRepository, never()).flush();
        verifyNoInteractions(actionRepository, codeGenerator, eventPublisher);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = IncidentStatus.class, names = "OPEN", mode = EnumSource.Mode.EXCLUDE)
    @DisplayName("El técnico asignado solo puede iniciar, registrar o resolver desde el estado permitido")
    void operarComoTecnico_rechazaLosEstadosInvalidosParaIniciarRegistrarYResolver(IncidentStatus estado) {
        incidencia.assignTechnician(tecnico);
        ReflectionTestUtils.setField(incidencia, "status", estado);
        cargarIncidencia();
        autenticar(Persona.TECNICO);
        String correo = Persona.TECNICO.correo;

        if (estado != IncidentStatus.ASSIGNED) {
            assertThatThrownBy(() -> service.startIncident(ID, correo))
                    .isInstanceOf(InvalidIncidentStatusTransitionException.class)
                    .hasMessage("Solo se puede iniciar una incidencia asignada.");
        }
        if (estado != IncidentStatus.IN_PROGRESS) {
            assertThatThrownBy(() -> service.recordWorkPerformed(ID, ACTUACION, correo))
                    .isInstanceOf(InvalidIncidentStatusTransitionException.class)
                    .hasMessage("Solo se puede registrar una actuación en una incidencia en progreso.");
            assertThatThrownBy(() -> service.resolveIncident(ID, correo))
                    .isInstanceOf(InvalidIncidentStatusTransitionException.class)
                    .hasMessage("Solo se puede resolver una incidencia en progreso.");
        }
        assertThat(incidencia.getStatus()).isEqualTo(estado);
        verify(incidentRepository, never()).flush();
        verifyNoInteractions(actionRepository, codeGenerator, eventPublisher);
    }

    @Test
    @DisplayName("La primera resolución requiere al menos una actuación de trabajo")
    void resolverIncidencia_exigeAlMenosUnaActuacionAntesDeLaPrimeraResolucion() {
        iniciarParaPrueba();
        cargarIncidencia();
        autenticar(Persona.TECNICO);
        when(actionRepository.existsByIncidentIdAndType(ID, IncidentActionType.WORK_PERFORMED)).thenReturn(false);

        assertThatThrownBy(() -> service.resolveIncident(ID, Persona.TECNICO.correo))
                .isInstanceOf(IncidentActionRequiredException.class)
                .hasMessage("Debe registrarse al menos una actuación antes de resolver la incidencia.");
        assertThat(incidencia.getStatus()).isEqualTo(IncidentStatus.IN_PROGRESS);
        verify(incidentRepository, never()).flush();
    }

    @Test
    @DisplayName("Tras un rechazo, volver a resolver requiere trabajo estrictamente posterior al rechazo vigente")
    void resolverIncidencia_trasUnRechazo_exigeUnaActuacionPosteriorAlRechazoVigente() {
        prepararRechazoVigente();
        cargarIncidencia();
        autenticar(Persona.TECNICO);
        when(actionRepository.existsByIncidentIdAndTypeAndCreatedAtAfter(ID, IncidentActionType.WORK_PERFORMED, FECHA_RECHAZO))
                .thenReturn(false);

        assertThatThrownBy(() -> service.resolveIncident(ID, Persona.TECNICO.correo))
                .isInstanceOf(IncidentActionRequiredException.class)
                .hasMessage("Debe registrarse una actuación posterior al rechazo antes de volver a resolver la incidencia.");
        assertThat(incidencia.getResolutionRejectedAt()).isEqualTo(FECHA_RECHAZO);
        assertThat(incidencia.getStatus()).isEqualTo(IncidentStatus.IN_PROGRESS);
        verify(actionRepository, never()).existsByIncidentIdAndType(ID, IncidentActionType.WORK_PERFORMED);
        verify(incidentRepository, never()).flush();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("Con la actuación exigida, resolver registra la fecha y limpia el rechazo vigente")
    void resolverIncidencia_conLaActuacionRequerida_registraLaFechaYLimpiaElRechazoVigente(boolean trasRechazo) {
        if (trasRechazo) {
            prepararRechazoVigente();
            when(actionRepository.existsByIncidentIdAndTypeAndCreatedAtAfter(ID, IncidentActionType.WORK_PERFORMED, FECHA_RECHAZO))
                    .thenReturn(true);
        } else {
            iniciarParaPrueba();
            when(actionRepository.existsByIncidentIdAndType(ID, IncidentActionType.WORK_PERFORMED)).thenReturn(true);
        }
        cargarIncidencia();
        autenticar(Persona.TECNICO);

        IncidentResponse resuelta = service.resolveIncident(ID, Persona.TECNICO.correo);

        assertThat(resuelta.status().code()).isEqualTo("RESOLVED");
        assertThat(resuelta.resolvedAt()).isNotNull();
        assertThat(resuelta.resolutionRejectedReason()).isNull();
        assertThat(resuelta.resolutionRejectedAt()).isNull();
        verify(actionRepository, never()).save(any(IncidentAction.class));
        verify(incidentRepository).flush();
    }

    @Test
    @DisplayName("El rechazo registra el motivo y el autor y publica el mismo código REJ que el historial")
    void rechazarResolucion_guardaElMotivoYElAutorYPublicaElMismoCodigoREJDelHistorial() {
        iniciarParaPrueba();
        incidencia.resolve();
        Instant inicio = incidencia.getStartedAt();
        cargarIncidencia();
        autenticar(Persona.RESPONSABLE);
        when(codeGenerator.generate(eq("REJ"), any())).thenReturn(REJ);

        IncidentResponse respuesta = service.rejectIncidentResolution(ID, MOTIVO, Persona.RESPONSABLE.correo);

        ArgumentCaptor<IncidentAction> entrada = ArgumentCaptor.forClass(IncidentAction.class);
        verify(actionRepository).save(entrada.capture());
        IncidentAction rechazo = entrada.getValue();
        assertThat(rechazo.getIncident()).isSameAs(incidencia);
        assertThat(rechazo.getIncidentActionCode()).isEqualTo(REJ);
        assertThat(rechazo.getType()).isEqualTo(IncidentActionType.RESOLUTION_REJECTED);
        assertThat(rechazo.getWorkPerformed()).isEqualTo(MOTIVO);
        assertThat(rechazo.getRecordedBy()).isSameAs(responsable);
        assertThat(rechazo.getCreatedAt()).isNotNull().isEqualTo(respuesta.resolutionRejectedAt());
        assertThat(respuesta.status().code()).isEqualTo("IN_PROGRESS");
        assertThat(respuesta.resolvedAt()).isNull();
        assertThat(respuesta.startedAt()).isEqualTo(inicio);
        assertThat(respuesta.assignedTechnician().id()).isEqualTo(Persona.TECNICO.id);
        assertThat(respuesta.resolutionRejectedReason()).isEqualTo(MOTIVO);
        verify(incidentRepository).flush();
        verify(eventPublisher).publishEvent(new IncidentResolutionRejectedEvent(
                INC, rechazo.getIncidentActionCode(), Persona.TECNICO.id, MOTIVO));
    }

    @ParameterizedTest(name = "{0}, {1}")
    @CsvSource({"COMUNICADOR, RESOLVED", "RESPONSABLE, OPEN", "RESPONSABLE, ASSIGNED",
            "RESPONSABLE, IN_PROGRESS", "RESPONSABLE, CLOSED"})
    @DisplayName("El rechazo y el cierre requieren al inspector responsable y una incidencia resuelta")
    void rechazarOCerrarIncidencia_rechazaAlInspectorNoResponsableYLosEstadosDistintosDeResuelta(
            Persona solicitante, IncidentStatus estado
    ) {
        ReflectionTestUtils.setField(incidencia, "status", estado);
        cargarIncidencia();
        autenticar(solicitante);
        Class<? extends RuntimeException> error = solicitante == Persona.RESPONSABLE
                ? InvalidIncidentStatusTransitionException.class : IncidentAccessDeniedException.class;

        assertThatThrownBy(() -> service.rejectIncidentResolution(ID, MOTIVO, solicitante.correo)).isInstanceOf(error);
        assertThatThrownBy(() -> service.closeIncident(ID, solicitante.correo)).isInstanceOf(error);
        assertThat(incidencia.getStatus()).isEqualTo(estado);
        verify(incidentRepository, never()).flush();
        verifyNoInteractions(actionRepository, codeGenerator, eventPublisher);
    }

    @Test
    @DisplayName("El inspector responsable puede cerrar una incidencia resuelta")
    void cerrarIncidencia_pasaDeResueltaACerradaYRegistraLaFecha() {
        iniciarParaPrueba();
        incidencia.resolve();
        Instant fechaResolucion = incidencia.getResolvedAt();
        cargarIncidencia();
        autenticar(Persona.RESPONSABLE);

        IncidentResponse cerrada = service.closeIncident(ID, Persona.RESPONSABLE.correo);

        assertThat(cerrada.status().code()).isEqualTo("CLOSED");
        assertThat(cerrada.closedAt()).isNotNull();
        assertThat(cerrada.resolvedAt()).isEqualTo(fechaResolucion);
        verify(incidentRepository).flush();
    }

    private void cargarIncidencia() {
        when(incidentRepository.findById(ID)).thenReturn(Optional.of(incidencia));
    }

    private User autenticar(Persona persona) {
        User usuario = usuario(persona);
        when(userRepository.findByEmail(persona.correo)).thenReturn(Optional.of(usuario));
        return usuario;
    }

    private void prepararDestinatario(Persona persona, CondicionDestinatario condicion) {
        if (condicion == CondicionDestinatario.INEXISTENTE) {
            when(userRepository.findById(persona.id)).thenReturn(Optional.empty());
        } else {
            Role rol = condicion == CondicionDestinatario.OTRO_ROL ? Role.ROLE_ADMINISTRATOR : persona.rol;
            User destinatario = usuario(persona, rol, condicion != CondicionDestinatario.DESHABILITADO);
            when(userRepository.findById(persona.id)).thenReturn(Optional.of(destinatario));
        }
    }

    private IncidentResponse asignar(Persona destinatario, Persona solicitante) {
        return service.assignMaintenanceTechnicianToIncident(
                ID, new AssignMaintenanceTechnicianToIncidentRequest(destinatario.id), solicitante.correo
        );
    }

    private IncidentResponse traspasar(Persona destinatario, Persona solicitante) {
        return service.reassignResponsibleInspector(ID, destinatario.id, solicitante.correo);
    }

    private void iniciarParaPrueba() {
        incidencia.assignTechnician(tecnico);
        incidencia.start();
    }

    private void prepararRechazoVigente() {
        iniciarParaPrueba();
        incidencia.resolve();
        incidencia.rejectResolution(MOTIVO);
        ReflectionTestUtils.setField(incidencia, "resolutionRejectedAt", FECHA_RECHAZO);
    }

    private IncidentAction actuacion() {
        IncidentAction actuacion = conId(new IncidentAction(ACT, incidencia, TRABAJO, tecnico), ID_ACTUACION);
        ReflectionTestUtils.setField(actuacion, "createdAt", FECHA_RECHAZO.minusSeconds(1));
        return actuacion;
    }

    private static <T> Page<T> pagina(T entrada) {
        return new PageImpl<>(List.of(entrada), SOLICITUD, 3);
    }

    private static void comprobarPaginaDeIncidencias(PageResponse<IncidentResponse> respuesta) {
        assertThat(respuesta.content()).extracting(IncidentResponse::incidentCode).containsExactly(INC);
        comprobarMetadatos(respuesta);
    }

    private static void comprobarMetadatos(PageResponse<?> respuesta) {
        assertThat(respuesta.page()).isEqualTo(PAGINA);
        assertThat(respuesta.size()).isEqualTo(TAMANO);
        assertThat(respuesta.totalElements()).isEqualTo(3);
        assertThat(respuesta.totalPages()).isEqualTo(2);
    }

    private static <T> T conId(T entidad, long id) {
        ReflectionTestUtils.setField(entidad, "id", id);
        return entidad;
    }

    private static User usuario(Persona persona) {
        return usuario(persona, persona.rol, true);
    }

    private static User usuario(Persona persona, Role rol, boolean habilitado) {
        User usuario = mock(User.class);
        lenient().when(usuario.getId()).thenReturn(persona.id);
        lenient().when(usuario.getRole()).thenReturn(rol);
        lenient().when(usuario.isEnabled()).thenReturn(habilitado);
        return usuario;
    }

    private static Preventive preventivo() {
        Machine maquina = mock(Machine.class);
        lenient().when(maquina.getId()).thenReturn(51L);
        lenient().when(maquina.getStatus()).thenReturn(MachineStatus.ACTIVE);
        PreventivePlan plan = mock(PreventivePlan.class);
        lenient().when(plan.getId()).thenReturn(52L);
        PreventivePlanAssignment asignacion = mock(PreventivePlanAssignment.class);
        lenient().when(asignacion.getId()).thenReturn(53L);
        lenient().when(asignacion.getMachine()).thenReturn(maquina);
        lenient().when(asignacion.getPreventivePlan()).thenReturn(plan);
        Preventive preventivo = mock(Preventive.class);
        lenient().when(preventivo.getId()).thenReturn(ID_PREVENTIVO);
        lenient().when(preventivo.getPreventivePlanAssignment()).thenReturn(asignacion);
        lenient().when(preventivo.getStatus()).thenReturn(PreventiveStatus.IN_PROGRESS);
        return preventivo;
    }

    private enum Persona {
        ADMINISTRADOR(11L, "admin@example.com", Role.ROLE_ADMINISTRATOR),
        COMUNICADOR(21L, "comunicador@example.com", Role.ROLE_INSPECTOR),
        RESPONSABLE(22L, "responsable@example.com", Role.ROLE_INSPECTOR),
        OTRO_INSPECTOR(23L, "otro.inspector@example.com", Role.ROLE_INSPECTOR),
        TECNICO(31L, "tecnico@example.com", Role.ROLE_MAINTENANCE_TECHNICIAN),
        OTRO_TECNICO(32L, "otro.tecnico@example.com", Role.ROLE_MAINTENANCE_TECHNICIAN);

        private final long id;
        private final String correo;
        private final Role rol;

        Persona(long id, String correo, Role rol) {
            this.id = id;
            this.correo = correo;
            this.rol = rol;
        }
    }

    private enum CondicionDestinatario {
        INEXISTENTE,
        DESHABILITADO,
        OTRO_ROL
    }

    private enum AmbitoPersonal {
        ASIGNADAS,
        COMUNICADAS,
        A_CARGO
    }
}
