package eus.birtlh.g3.preventive;

import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.function.Function;

import static eus.birtlh.g3.preventive.PreventiveStatus.ASSIGNED;
import static eus.birtlh.g3.preventive.PreventiveStatus.IN_PROGRESS;
import static eus.birtlh.g3.preventive.PreventiveStatus.PENDING;
import static eus.birtlh.g3.preventive.PreventiveTestData.ADMIN;
import static eus.birtlh.g3.preventive.PreventiveTestData.ANE;
import static eus.birtlh.g3.preventive.PreventiveTestData.OTRO_ADMIN;
import static eus.birtlh.g3.preventive.PreventiveTestData.TRABAJO;
import static eus.birtlh.g3.preventive.PreventiveTestData.VENCIMIENTO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PreventiveRepositoryTest extends PreventivePersistenceSupport {

    private PreventivePlanAssignment asignacion;
    private PreventivePlanAssignment otraAsignacion;

    @BeforeEach
    void prepararAsignaciones() {
        asignacion = asignacion("PPA0000001", plan("PLN0000001", "Revisión"), 101);
        otraAsignacion = asignacion("PPA0000002", plan("PLN0000002", "Estanqueidad"), 102);
    }

    @Test
    @DisplayName("El preventivo conserva su vencimiento y los datos históricos del plan")
    void guardarPreventivo_persisteLaAsignacionElVencimientoYLosDatosCopiadosDelPlan() {
        var preventivo = preventivo("PRV0000001", asignacion, VENCIMIENTO);
        asignacion.getPreventivePlan().changeName("Otro nombre");
        entityManager.flush();
        entityManager.clear();

        var guardado = preventivos.findById(preventivo.getId()).orElseThrow();
        assertThat(guardado.getPreventivePlanAssignment().getId()).isEqualTo(asignacion.getId());
        assertThat(guardado.getDueDate()).isEqualTo(VENCIMIENTO);
        assertThat(guardado.getPlanName()).isEqualTo("Revisión");
        assertThat(guardado.getPlanDescription()).isEqualTo("Medir la presión.");
        assertThat(guardado.getStatus()).isEqualTo(PENDING);
        assertThat(guardado.getCreatedAt()).isNotNull();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("La persistencia impide duplicar el código PRV o el vencimiento de una asignación")
    void guardarPreventivo_rechazaCodigoDuplicadoOMismaAsignacionYVencimiento(boolean mismoCodigo) {
        preventivo("PRV0000001", asignacion, VENCIMIENTO);
        preventivos.flush();
        assertThatThrownBy(() -> {
            preventivo(mismoCodigo ? "PRV0000001" : "PRV0000002",
                    mismoCodigo ? otraAsignacion : asignacion, VENCIMIENTO);
            preventivos.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("La búsqueda parcial de preventivos por código ignora las mayúsculas")
    void buscarPreventivosPorCodigo_devuelveCoincidenciasParcialesSinDistinguirMayusculas() {
        var p1 = preventivo("PRV1230001", asignacion, VENCIMIENTO);
        var p2 = preventivo("PRV1230002", otraAsignacion, VENCIMIENTO);
        preventivo("PRV9990001", otraAsignacion, VENCIMIENTO.plusDays(1));

        comprobarDosPaginas(p -> preventivos.findByPreventiveCodeContainingIgnoreCase("pRv123", p), p2, p1);
        assertThat(preventivos.findByPreventiveCodeContainingIgnoreCase("prv1230001", LISTADO).getContent())
                .extracting(Preventive::getId).containsExactly(p1.getId());
    }

    @Test
    @DisplayName("Cada consulta de preventivos aplica el filtro de relación o estado indicado")
    void filtrarPreventivosPorPlanMaquinaEstadoOInspector_devuelveSoloLosRelacionados() {
        var propio = preventivo("PRV0000001", asignacion, VENCIMIENTO);
        propio.assignInspector(usuario(201), usuario(203));
        var otro = preventivo("PRV0000002", otraAsignacion, VENCIMIENTO);

        assertThat(preventivos.findByPreventivePlanAssignmentPreventivePlanId(
                asignacion.getPreventivePlan().getId(), LISTADO).getContent()).containsExactly(propio);
        assertThat(preventivos.findByPreventivePlanAssignmentMachineId(102L, LISTADO).getContent()).containsExactly(otro);
        assertThat(preventivos.findByStatus(PENDING, LISTADO).getContent()).containsExactly(otro);
        assertThat(preventivos.findByAssignedInspectorId(201L, LISTADO).getContent()).containsExactly(propio);
    }

    @ParameterizedTest
    @ValueSource(strings = {"listado", "codigo", "estado"})
    @DisplayName("El listado del inspector excluye preventivos ajenos antes de paginar")
    void listarPreventivosDelInspector_aplicaElCodigoOEstadoAntesDePaginar(String filtro) {
        var primero = preventivo("PRV1230001", asignacion, VENCIMIENTO);
        var segundo = preventivo("PRV1230002", asignacion, VENCIMIENTO.plusDays(1));
        var ajeno = preventivo("PRV1230003", otraAsignacion, VENCIMIENTO);
        primero.assignInspector(usuario(201), usuario(203));
        segundo.assignInspector(usuario(201), usuario(203));
        ajeno.assignInspector(usuario(202), usuario(203));
        if (!filtro.equals("listado")) {
            var fueraDelFiltro = preventivo("PRV9990001", asignacion, VENCIMIENTO.plusDays(2));
            fueraDelFiltro.assignInspector(usuario(201), usuario(203));
            fueraDelFiltro.start();
        }

        Function<Pageable, Page<Preventive>> consulta = switch (filtro) {
            case "listado" -> p -> preventivos.findByAssignedInspectorEmail(ANE, p);
            case "codigo" -> p -> preventivos.findByAssignedInspectorEmailAndPreventiveCodeContainingIgnoreCase(
                    ANE, "pRv123", p);
            case "estado" -> p -> preventivos.findByAssignedInspectorEmailAndStatus(ANE, ASSIGNED, p);
            default -> throw new AssertionError(filtro);
        };
        comprobarDosPaginas(consulta, segundo, primero);
        var paginaAjena = preventivos.findByAssignedInspectorEmailAndPreventiveCodeContainingIgnoreCase(
                ANE, "prv1230003", pagina(0, 1));
        assertThat(paginaAjena.getContent()).isEmpty();
        assertThat(paginaAjena.getTotalElements()).isZero();
    }

    @Test
    @DisplayName("La consulta del administrador usa la asignación vigente")
    void listarPreventivosAsignadosPorAdministrador_usaElAdministradorDeLaAsignacionVigente() {
        var preventivo = preventivo("PRV0000001", asignacion, VENCIMIENTO);
        preventivo.assignInspector(usuario(201), usuario(203));
        assertThat(preventivos.findByAssignedByAdministratorEmail(ADMIN, LISTADO).getContent()).containsExactly(preventivo);
        preventivo.reassignInspector(usuario(202), usuario(204));
        assertThat(preventivos.findByAssignedByAdministratorEmail(ADMIN, LISTADO).getContent()).isEmpty();
        assertThat(preventivos.findByAssignedByAdministratorEmail(OTRO_ADMIN, LISTADO).getContent()).containsExactly(preventivo);
    }

    @Test
    @DisplayName("El filtro por vencimiento incluye ambas fechas del intervalo")
    void filtrarPorVencimiento_incluyeLasDosFechasLimite() {
        preventivo("PRV0000001", asignacion, VENCIMIENTO.minusDays(1));
        var inicio = preventivo("PRV0000002", asignacion, VENCIMIENTO);
        var fin = preventivo("PRV0000003", asignacion, VENCIMIENTO.plusDays(1));
        preventivo("PRV0000004", asignacion, VENCIMIENTO.plusDays(2));
        assertThat(preventivos.findByDueDateBetween(VENCIMIENTO, VENCIMIENTO.plusDays(1), LISTADO).getContent())
                .containsExactly(fin, inicio);
    }

    @Test
    @DisplayName("La consulta de cumplimiento aplica los filtros y los límites del periodo")
    void consultarCumplimientoMensual_respetaLosLimitesDelPeriodoYLosFiltros() {
        var anterior = preventivo("PRV0000001", asignacion, VENCIMIENTO.minusDays(1));
        var dentro = preventivo("PRV0000002", asignacion, VENCIMIENTO);
        var otraMaquina = preventivo("PRV0000003", otraAsignacion, VENCIMIENTO);
        var siguiente = preventivo("PRV0000004", asignacion, VENCIMIENTO.plusMonths(1));
        dentro.start();
        dentro.recordWorkPerformed(TRABAJO);
        dentro.complete();

        var hasta = VENCIMIENTO.plusMonths(1);
        Long planId = asignacion.getPreventivePlan().getId();
        assertThat(preventivos.findForMonthlyCompliance(VENCIMIENTO, hasta, null, null))
                .extracting(PreventiveRepository.PreventiveComplianceRow::getDueDate)
                .containsExactlyInAnyOrder(dentro.getDueDate(), otraMaquina.getDueDate())
                .doesNotContain(anterior.getDueDate(), siguiente.getDueDate());
        assertThat(preventivos.findForMonthlyCompliance(VENCIMIENTO, hasta, 101L, null)).hasSize(1);
        assertThat(preventivos.findForMonthlyCompliance(VENCIMIENTO, hasta, null, planId)).hasSize(1);
        assertThat(preventivos.findForMonthlyCompliance(VENCIMIENTO, hasta, 102L, planId)).isEmpty();
        assertThat(preventivos.findForMonthlyCompliance(VENCIMIENTO, hasta, 101L, planId))
                .singleElement().satisfies(fila -> assertThat(fila.getCompletedAt()).isNotNull());
    }

    @Test
    @DisplayName("La carga por inspector cuenta por separado los asignados y los iniciados")
    void contarCargaDeInspectores_separaAsignadosYEnProgresoYExcluyeElResto() {
        var asignado = preventivo("PRV0000001", asignacion, VENCIMIENTO);
        var iniciado = preventivo("PRV0000002", asignacion, VENCIMIENTO.plusDays(1));
        var completado = preventivo("PRV0000003", asignacion, VENCIMIENTO.plusDays(2));
        var ajeno = preventivo("PRV0000004", otraAsignacion, VENCIMIENTO);
        preventivo("PRV0000005", otraAsignacion, VENCIMIENTO.plusDays(1));
        asignado.assignInspector(usuario(201), usuario(203));
        iniciado.assignInspector(usuario(201), usuario(203));
        iniciado.start();
        completado.assignInspector(usuario(201), usuario(203));
        completado.start();
        completado.recordWorkPerformed(TRABAJO);
        completado.complete();
        ajeno.assignInspector(usuario(202), usuario(203));

        assertThat(preventivos.findInspectorPreventiveWorkload(ASSIGNED, IN_PROGRESS))
                .satisfiesExactly(primera -> {
                    assertThat(primera.getInspectorId()).isEqualTo(201L);
                    assertThat(primera.getAssignedCount()).isEqualTo(1);
                    assertThat(primera.getInProgressCount()).isEqualTo(1);
                }, segunda -> {
                    assertThat(segunda.getInspectorId()).isEqualTo(202L);
                    assertThat(segunda.getAssignedCount()).isEqualTo(1);
                    assertThat(segunda.getInProgressCount()).isZero();
                });
    }

    private void comprobarDosPaginas(Function<Pageable, Page<Preventive>> consulta, Preventive segundo, Preventive primero) {
        var paginaInicial = consulta.apply(pagina(0, 1));
        var paginaSiguiente = consulta.apply(pagina(1, 1));
        assertThat(paginaInicial.getContent()).extracting(Preventive::getId).containsExactly(segundo.getId());
        assertThat(paginaSiguiente.getContent()).extracting(Preventive::getId).containsExactly(primero.getId());
        assertThat(paginaInicial.getTotalElements()).isEqualTo(2);
        assertThat(paginaSiguiente.getTotalPages()).isEqualTo(2);
    }
}
