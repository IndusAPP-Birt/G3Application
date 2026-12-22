package eus.birtlh.g3.preventive;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.preventive.dto.execution.AssignInspectorToPreventiveRequest;
import eus.birtlh.g3.preventive.dto.execution.PreventiveResponse;
import eus.birtlh.g3.preventive.dto.execution.RecordPreventiveWorkRequest;
import eus.birtlh.g3.preventive.event.PreventiveAssignedEvent;
import eus.birtlh.g3.preventive.exceptions.assignment.InspectorDisabledException;
import eus.birtlh.g3.preventive.exceptions.assignment.InspectorNotAssignedToPreventiveException;
import eus.birtlh.g3.preventive.exceptions.execution.InvalidPreventiveDateRangeException;
import eus.birtlh.g3.preventive.exceptions.execution.InvalidPreventiveStatusTransitionException;
import eus.birtlh.g3.preventive.exceptions.execution.PreventiveNotFoundException;
import eus.birtlh.g3.preventive.exceptions.execution.PreventiveWorkReportRequiredException;
import eus.birtlh.g3.preventive.exceptions.execution.UserIsNotInspectorException;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.exception.UserNotFoundException;
import eus.birtlh.g3.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static eus.birtlh.g3.preventive.PreventiveStatus.ASSIGNED;
import static eus.birtlh.g3.preventive.PreventiveStatus.COMPLETED;
import static eus.birtlh.g3.preventive.PreventiveStatus.IN_PROGRESS;
import static eus.birtlh.g3.preventive.PreventiveStatus.PENDING;
import static eus.birtlh.g3.preventive.PreventiveTestData.ADMINISTRADOR;
import static eus.birtlh.g3.preventive.PreventiveTestData.INSPECTOR;
import static eus.birtlh.g3.preventive.PreventiveTestData.TRABAJO;
import static eus.birtlh.g3.preventive.PreventiveTestData.VENCIMIENTO;
import static eus.birtlh.g3.preventive.PreventiveTestData.preventivo;
import static eus.birtlh.g3.preventive.PreventiveTestData.usuario;
import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static eus.birtlh.g3.user.Role.ROLE_MAINTENANCE_TECHNICIAN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PreventiveServiceTest {

    private static final long ID = 4;
    private static final long ID_INSPECTOR = 10;
    private static final AssignInspectorToPreventiveRequest ASIGNAR = new AssignInspectorToPreventiveRequest(ID_INSPECTOR);
    private static final RecordPreventiveWorkRequest INFORME = new RecordPreventiveWorkRequest(TRABAJO);
    private static final PageRequest PAGINA = PageRequest.of(1, 1, Sort.by("id").descending());

    private final PreventiveRepository repositorio = mock(PreventiveRepository.class);
    private final UserRepository usuarios = mock(UserRepository.class);
    private final ApplicationEventPublisher eventos = mock(ApplicationEventPublisher.class);
    private final PreventiveService servicio = new PreventiveService(repositorio, usuarios, eventos);
    private final User inspector = usuario(ID_INSPECTOR, INSPECTOR, ROLE_INSPECTOR, true);
    private final User administrador = usuario(11, ADMINISTRADOR, ROLE_ADMINISTRATOR, true);

    @Test
    @DisplayName("El catálogo incluye los cuatro estados del preventivo")
    void listarEstados_devuelveElCatalogoCompleto() {
        assertThat(servicio.getAllStatuses()).extracting(CatalogOptionResponse::code)
                .containsExactly("PENDING", "ASSIGNED", "IN_PROGRESS", "COMPLETED");
    }

    @ParameterizedTest
    @ValueSource(strings = {"todos", "plan", "estado", "inspector", "vencimiento", "mis preventivos", "mi estado", "mi asignacion"})
    @DisplayName("El listado de preventivos aplica los criterios antes de devolver la página")
    void listarPreventivos_respetaLosFiltrosElOrdenYLosMetadatosDePaginacion(String filtro) {
        var resultado = new PageImpl<>(List.of(preventivo()), PAGINA, 3);

        var respuesta = switch (filtro) {
            case "todos" -> {
                when(repositorio.findAll(PAGINA)).thenReturn(resultado);
                yield servicio.getAllPreventives(1, 1);
            }
            case "plan" -> {
                when(repositorio.findByPreventivePlanAssignmentPreventivePlanId(1L, PAGINA)).thenReturn(resultado);
                yield servicio.getPreventivesByPreventivePlanId(1, 1, 1L);
            }
            case "estado" -> {
                when(repositorio.findByStatus(PENDING, PAGINA)).thenReturn(resultado);
                yield servicio.getPreventivesByStatus(1, 1, PENDING);
            }
            case "inspector" -> {
                when(repositorio.findByAssignedInspectorId(ID_INSPECTOR, PAGINA)).thenReturn(resultado);
                yield servicio.getPreventivesByAssignedInspectorId(1, 1, ID_INSPECTOR);
            }
            case "vencimiento" -> {
                when(repositorio.findByDueDateBetween(VENCIMIENTO, VENCIMIENTO, PAGINA)).thenReturn(resultado);
                yield servicio.getPreventivesByDueDate(1, 1, VENCIMIENTO, VENCIMIENTO);
            }
            case "mis preventivos" -> {
                when(repositorio.findByAssignedInspectorEmail(INSPECTOR, PAGINA)).thenReturn(resultado);
                yield servicio.getPreventivesByAuthenticatedAssignedInspector(1, 1, INSPECTOR, null);
            }
            case "mi estado" -> {
                when(repositorio.findByAssignedInspectorEmailAndStatus(INSPECTOR, ASSIGNED, PAGINA)).thenReturn(resultado);
                yield servicio.getAssignedPreventivesByStatus(1, 1, INSPECTOR, ASSIGNED);
            }
            case "mi asignacion" -> {
                when(repositorio.findByAssignedByAdministratorEmail(ADMINISTRADOR, PAGINA)).thenReturn(resultado);
                yield servicio.getPreventivesAssignedByAuthenticatedAdministrator(1, 1, ADMINISTRADOR);
            }
            default -> throw new AssertionError(filtro);
        };

        comprobarPagina(respuesta);
    }

    @Test
    @DisplayName("Las búsquedas global y personal por código recortan el texto")
    void buscarPreventivos_porCodigoRecortaElTextoEnLaConsultaGeneralYEnMisPreventivos() {
        var resultado = new PageImpl<>(List.of(preventivo()), PAGINA, 3);
        when(repositorio.findByPreventiveCodeContainingIgnoreCase("pRv", PAGINA)).thenReturn(resultado);
        when(repositorio.findByAssignedInspectorEmailAndPreventiveCodeContainingIgnoreCase(INSPECTOR, "pRv", PAGINA))
                .thenReturn(resultado);

        comprobarPagina(servicio.getPreventivesByCode(1, 1, " pRv "));
        comprobarPagina(servicio.getPreventivesByAuthenticatedAssignedInspector(1, 1, INSPECTOR, " pRv "));
    }

    @Test
    @DisplayName("El filtro de vencimiento rechaza un rango de fechas invertido")
    void buscarPreventivos_porVencimientoRechazaUnRangoInvertido() {
        assertThatThrownBy(() -> servicio.getPreventivesByDueDate(0, 1, VENCIMIENTO.plusDays(1), VENCIMIENTO))
                .isInstanceOf(InvalidPreventiveDateRangeException.class);
        verifyNoInteractions(repositorio);
    }

    @Test
    @DisplayName("Consultar un preventivo inexistente devuelve el error previsto")
    void consultarPreventivo_siNoExisteDevuelveElErrorEsperado() {
        assertThatThrownBy(() -> servicio.getPreventiveById(99L))
                .isInstanceOf(PreventiveNotFoundException.class).hasMessageContaining("99");
    }

    @Test
    @DisplayName("La primera asignación cambia el estado y publica el evento")
    void asignarInspector_pasaDePendienteAAsignadoYPublicaElEvento() {
        prepararPreventivo(PENDING);
        prepararAsignacion();

        var respuesta = servicio.assignInspectorToPreventive(ID, ASIGNAR, ADMINISTRADOR);

        assertThat(respuesta.status()).isEqualTo(ASSIGNED);
        assertThat(respuesta.assignedInspector().id()).isEqualTo(ID_INSPECTOR);
        assertThat(respuesta.assignedByAdministrator().id()).isEqualTo(administrador.getId());
        var orden = inOrder(repositorio, eventos);
        orden.verify(repositorio).flush();
        orden.verify(eventos).publishEvent(new PreventiveAssignedEvent(ID, ID_INSPECTOR, false));
    }

    @Test
    @DisplayName("La reasignación publica el evento y conserva el progreso")
    void reasignarInspector_publicaElEventoYConservaElEstadoYElTrabajoPrevio() {
        var preventivo = prepararPreventivo(IN_PROGRESS);
        preventivo.reassignInspector(usuario(12, "leire@example.com", ROLE_INSPECTOR, true), administrador);
        preventivo.recordWorkPerformed(TRABAJO);
        var inicio = preventivo.getStartedAt();
        prepararAsignacion();

        var respuesta = servicio.assignInspectorToPreventive(ID, ASIGNAR, ADMINISTRADOR);

        assertThat(respuesta.assignedInspector().id()).isEqualTo(ID_INSPECTOR);
        assertThat(respuesta.status()).isEqualTo(IN_PROGRESS);
        assertThat(respuesta.startedAt()).isEqualTo(inicio);
        assertThat(respuesta.workPerformed()).isEqualTo(TRABAJO);
        verify(eventos).publishEvent(new PreventiveAssignedEvent(ID, ID_INSPECTOR, true));
    }

    @ParameterizedTest
    @EnumSource(value = PreventiveStatus.class, names = {"ASSIGNED", "IN_PROGRESS"})
    @DisplayName("Repetir la asignación al mismo inspector conserva los datos y omite el evento")
    void reasignarAlMismoInspector_conservaLosDatosSinPublicarOtroEvento(PreventiveStatus estado) {
        var preventivo = prepararPreventivo(estado);
        var fecha = preventivo.getAssignedAt();
        prepararAsignacion();

        var respuesta = servicio.assignInspectorToPreventive(ID, ASIGNAR, ADMINISTRADOR);

        assertThat(respuesta.status()).isEqualTo(estado);
        assertThat(respuesta.assignedAt()).isEqualTo(fecha);
        verify(repositorio, never()).flush();
        verifyNoInteractions(eventos);
    }

    @Test
    @DisplayName("Un preventivo completado no admite otro inspector")
    void asignarInspector_rechazaUnPreventivoCompletado() {
        var preventivo = prepararPreventivo(COMPLETED);

        assertThatThrownBy(() -> servicio.assignInspectorToPreventive(ID, ASIGNAR, ADMINISTRADOR))
                .isInstanceOf(InvalidPreventiveStatusTransitionException.class);

        assertThat(preventivo.getStatus()).isEqualTo(COMPLETED);
        verifyNoInteractions(usuarios, eventos);
    }

    @ParameterizedTest
    @ValueSource(strings = {"inexistente", "otro rol", "deshabilitado"})
    @DisplayName("La asignación exige que el usuario exista y sea un inspector habilitado")
    void asignarInspector_rechazaUsuarioInexistenteDeOtroRolODeshabilitado(String caso) {
        var preventivo = prepararPreventivo(PENDING);
        var candidato = switch (caso) {
            case "otro rol" -> Optional.of(usuario(ID_INSPECTOR, INSPECTOR, ROLE_MAINTENANCE_TECHNICIAN, true));
            case "deshabilitado" -> Optional.of(usuario(ID_INSPECTOR, INSPECTOR, ROLE_INSPECTOR, false));
            default -> Optional.<User>empty();
        };
        when(usuarios.findById(ID_INSPECTOR)).thenReturn(candidato);

        var error = switch (caso) {
            case "otro rol" -> UserIsNotInspectorException.class;
            case "deshabilitado" -> InspectorDisabledException.class;
            default -> UserNotFoundException.class;
        };
        assertThatThrownBy(() -> servicio.assignInspectorToPreventive(ID, ASIGNAR, ADMINISTRADOR)).isInstanceOf(error);
        assertThat(preventivo.getStatus()).isEqualTo(PENDING);
        verifyNoInteractions(eventos);
    }

    @ParameterizedTest
    @EnumSource(value = PreventiveStatus.class, names = {"ASSIGNED", "IN_PROGRESS", "COMPLETED"})
    @DisplayName("Solo un preventivo asignado puede pasar a estar en progreso")
    void iniciarPreventivo_soloPermitePasarDeAsignadoAEnProgreso(PreventiveStatus estado) {
        var preventivo = prepararPreventivo(estado);
        autenticarInspector();
        if (estado == ASSIGNED) {
            var respuesta = servicio.startPreventive(ID, INSPECTOR);
            assertThat(respuesta.status()).isEqualTo(IN_PROGRESS);
            assertThat(respuesta.startedAt()).isNotNull();
            verify(repositorio).flush();
        } else {
            assertThatThrownBy(() -> servicio.startPreventive(ID, INSPECTOR))
                    .isInstanceOf(InvalidPreventiveStatusTransitionException.class);
            assertThat(preventivo.getStatus()).isEqualTo(estado);
        }
    }

    @ParameterizedTest
    @EnumSource(value = PreventiveStatus.class, names = {"ASSIGNED", "IN_PROGRESS", "COMPLETED"})
    @DisplayName("El inspector solo puede guardar o corregir el informe mientras está en progreso")
    void registrarTrabajo_soloPermiteGuardarOCorregirElInformeEnProgreso(PreventiveStatus estado) {
        var preventivo = prepararPreventivo(estado);
        autenticarInspector();
        if (estado == IN_PROGRESS) {
            servicio.recordWorkPerformed(ID, new RecordPreventiveWorkRequest("Informe inicial."), INSPECTOR);
            var respuesta = servicio.recordWorkPerformed(ID, INFORME, INSPECTOR);
            assertThat(respuesta.workPerformed()).isEqualTo(TRABAJO);
            assertThat(respuesta.status()).isEqualTo(IN_PROGRESS);
        } else {
            String informe = preventivo.getWorkPerformed();
            assertThatThrownBy(() -> servicio.recordWorkPerformed(ID, INFORME, INSPECTOR))
                    .isInstanceOf(InvalidPreventiveStatusTransitionException.class);
            assertThat(preventivo.getWorkPerformed()).isEqualTo(informe);
        }
    }

    @Test
    @DisplayName("La finalización exige que el preventivo esté en progreso y tenga informe")
    void completarPreventivo_requiereEstadoEnProgresoYTrabajoRegistrado() {
        var preventivo = prepararPreventivo(ASSIGNED);
        autenticarInspector();
        assertThatThrownBy(() -> servicio.completePreventive(ID, INSPECTOR))
                .isInstanceOf(InvalidPreventiveStatusTransitionException.class);
        preventivo.start();
        assertThatThrownBy(() -> servicio.completePreventive(ID, INSPECTOR))
                .isInstanceOf(PreventiveWorkReportRequiredException.class);
        assertThat(preventivo.getStatus()).isEqualTo(IN_PROGRESS);
        assertThat(preventivo.getCompletedAt()).isNull();

        preventivo.recordWorkPerformed(TRABAJO);
        var respuesta = servicio.completePreventive(ID, INSPECTOR);
        assertThat(respuesta.status()).isEqualTo(COMPLETED);
        assertThat(respuesta.completedAt()).isNotNull();
    }

    @ParameterizedTest
    @CsvSource({"inicio,false", "trabajo,false", "finalizacion,false", "inicio,true", "trabajo,true", "finalizacion,true"})
    @DisplayName("El inicio, el informe y la finalización requieren al inspector asignado")
    void ejecutarPreventivo_rechazaAlInspectorNoAsignado(String operacion, boolean sinAsignar) {
        var preventivo = prepararPreventivo(sinAsignar ? PENDING : IN_PROGRESS);
        if (!sinAsignar) {
            preventivo.reassignInspector(usuario(12, "leire@example.com", ROLE_INSPECTOR, true), administrador);
        }
        autenticarInspector();

        assertThatThrownBy(() -> {
            switch (operacion) {
                case "inicio" -> servicio.startPreventive(ID, INSPECTOR);
                case "trabajo" -> servicio.recordWorkPerformed(ID, INFORME, INSPECTOR);
                case "finalizacion" -> servicio.completePreventive(ID, INSPECTOR);
                default -> throw new AssertionError(operacion);
            }
        }).isInstanceOf(InspectorNotAssignedToPreventiveException.class);

        verify(repositorio, never()).flush();
        assertThat(preventivo.getWorkPerformed()).isNull();
    }

    private Preventive prepararPreventivo(PreventiveStatus estado) {
        var preventivo = preventivo();
        if (estado != PENDING) {
            preventivo.assignInspector(inspector, administrador);
        }
        if (estado == IN_PROGRESS || estado == COMPLETED) {
            preventivo.start();
        }
        if (estado == COMPLETED) {
            preventivo.recordWorkPerformed(TRABAJO);
            preventivo.complete();
        }
        when(repositorio.findById(ID)).thenReturn(Optional.of(preventivo));
        return preventivo;
    }

    private void prepararAsignacion() {
        when(usuarios.findById(ID_INSPECTOR)).thenReturn(Optional.of(inspector));
        when(usuarios.findByEmail(ADMINISTRADOR)).thenReturn(Optional.of(administrador));
    }

    private void autenticarInspector() {
        when(usuarios.findByEmail(INSPECTOR)).thenReturn(Optional.of(inspector));
    }

    private void comprobarPagina(PageResponse<PreventiveResponse> respuesta) {
        assertThat(respuesta.page()).isEqualTo(1);
        assertThat(respuesta.size()).isEqualTo(1);
        assertThat(respuesta.totalElements()).isEqualTo(3);
        assertThat(respuesta.totalPages()).isEqualTo(3);
        assertThat(respuesta.content()).extracting(PreventiveResponse::preventiveCode).containsExactly("PRV0000001");
    }
}
