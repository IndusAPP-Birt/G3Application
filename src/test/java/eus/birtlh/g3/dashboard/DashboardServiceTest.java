package eus.birtlh.g3.dashboard;

import eus.birtlh.g3.dashboard.dto.incident.IncidentClosureTimeResponse;
import eus.birtlh.g3.dashboard.dto.incident.MachineIncidentActivityResponse;
import eus.birtlh.g3.dashboard.dto.incident.MachineIncidentCountResponse;
import eus.birtlh.g3.dashboard.dto.incident.MonthlyClosedIncidentsResponse;
import eus.birtlh.g3.dashboard.dto.incident.WeeklyIncidentActivityResponse;
import eus.birtlh.g3.dashboard.dto.preventive.MonthlyCompletedPreventivesResponse;
import eus.birtlh.g3.dashboard.dto.preventive.PreventiveGenerationForecastItemResponse;
import eus.birtlh.g3.dashboard.dto.preventive.WeeklyPreventiveActivityResponse;
import eus.birtlh.g3.dashboard.dto.summary.IncidentsBySeverityResponse;
import eus.birtlh.g3.dashboard.dto.summary.IncidentsByStatusResponse;
import eus.birtlh.g3.dashboard.dto.summary.InspectorPreventiveWorkloadResponse;
import eus.birtlh.g3.dashboard.dto.summary.PreventivesByStatusResponse;
import eus.birtlh.g3.dashboard.dto.summary.TechnicianIncidentWorkloadResponse;
import eus.birtlh.g3.dashboard.dto.work.InspectorWorkResponse;
import eus.birtlh.g3.dashboard.dto.work.MyWorkResponse;
import eus.birtlh.g3.dashboard.dto.work.TechnicianWorkResponse;
import eus.birtlh.g3.dashboard.exception.InvalidDashboardDateRangeException;
import eus.birtlh.g3.incident.IncidentSeverity;
import eus.birtlh.g3.incident.IncidentStatus;
import eus.birtlh.g3.incident.repository.IncidentRepository;
import eus.birtlh.g3.machine.Machine;
import eus.birtlh.g3.machine.MachineStatus;
import eus.birtlh.g3.machine.repository.MachineRepository;
import eus.birtlh.g3.preventive.PreventivePlan;
import eus.birtlh.g3.preventive.PreventivePlanAssignment;
import eus.birtlh.g3.preventive.PreventiveStatus;
import eus.birtlh.g3.preventive.repository.PreventivePlanAssignmentRepository;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import eus.birtlh.g3.user.exception.UserAccessDeniedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static eus.birtlh.g3.user.Role.ROLE_MAINTENANCE_TECHNICIAN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DashboardServiceTest {

    private static final ZoneId ZONA = ZoneId.of("Europe/Madrid");
    private static final LocalDate HOY = LocalDate.of(2026, 12, 16);
    private static final YearMonth MES_ACTUAL = YearMonth.from(HOY);
    private static final String CORREO = "ane@example.com";
    private static final LocalDate DIA_CAMBIO_HORARIO = LocalDate.of(2026, 3, 29);

    private final PreventiveRepository preventivos = mock(PreventiveRepository.class);
    private final IncidentRepository incidencias = mock(IncidentRepository.class);
    private final PreventivePlanAssignmentRepository asignaciones = mock(PreventivePlanAssignmentRepository.class);
    private final MachineRepository maquinas = mock(MachineRepository.class);
    private final DashboardService servicio = new DashboardService(preventivos, incidencias, asignaciones, maquinas);
    private MockedStatic<LocalDate> fechas;
    private MockedStatic<YearMonth> meses;

    @BeforeEach
    void fijarPeriodoDeReferencia() {
        ReflectionTestUtils.setField(servicio, "preventiveZone", ZONA.getId());
        fechas = mockStatic(LocalDate.class, CALLS_REAL_METHODS);
        fechas.when(() -> LocalDate.now(ZONA)).thenReturn(HOY);
        meses = mockStatic(YearMonth.class, CALLS_REAL_METHODS);
        meses.when(() -> YearMonth.now(ZONA)).thenReturn(MES_ACTUAL);
    }

    @AfterEach
    void restaurarFechas() {
        meses.closeOnDemand();
        fechas.closeOnDemand();
    }

    @Test
    @DisplayName("Mi trabajo del inspector cuenta sus preventivos e incidencias a cargo")
    void consultarMiTrabajo_comoInspectorDevuelveSusPreventivosEIncidencias() {
        when(preventivos.countByAssignedInspectorEmailAndStatus(CORREO, PreventiveStatus.ASSIGNED)).thenReturn(2L);
        when(preventivos.countByAssignedInspectorEmailAndStatus(CORREO, PreventiveStatus.IN_PROGRESS)).thenReturn(3L);
        when(preventivos.countByAssignedInspectorEmailAndDueDateBeforeAndStatusNot(
                CORREO, HOY, PreventiveStatus.COMPLETED
        )).thenReturn(1L);
        when(incidencias.countByResponsibleInspectorEmailAndStatus(CORREO, IncidentStatus.OPEN)).thenReturn(4L);
        when(incidencias.countByResponsibleInspectorEmailAndStatus(CORREO, IncidentStatus.RESOLVED)).thenReturn(5L);

        assertThat(servicio.getMyWork(CORREO, ROLE_INSPECTOR))
                .isEqualTo(new MyWorkResponse(new InspectorWorkResponse(2, 3, 1, 4, 5), null));
    }

    @Test
    @DisplayName("Mi trabajo del técnico incluye las incidencias pendientes tras rechazo")
    void consultarMiTrabajo_comoTecnicoDevuelveSusIncidenciasYLasPendientesTrasRechazo() {
        when(incidencias.countByAssignedTechnicianEmailAndStatus(CORREO, IncidentStatus.ASSIGNED)).thenReturn(2L);
        when(incidencias.countByAssignedTechnicianEmailAndStatus(CORREO, IncidentStatus.IN_PROGRESS)).thenReturn(3L);
        when(incidencias.countIncidentsAwaitingActionAfterRejection(CORREO, IncidentStatus.IN_PROGRESS)).thenReturn(1L);

        assertThat(servicio.getMyWork(CORREO, ROLE_MAINTENANCE_TECHNICIAN))
                .isEqualTo(new MyWorkResponse(null, new TechnicianWorkResponse(2, 3, 1)));
        verifyNoInteractions(preventivos);
    }

    @Test
    @DisplayName("Mi trabajo rechaza el rol de administrador")
    void consultarMiTrabajo_comoAdministradorRechazaLaConsulta() {
        assertThatThrownBy(() -> servicio.getMyWork(CORREO, ROLE_ADMINISTRATOR))
                .isInstanceOf(UserAccessDeniedException.class)
                .hasMessage("Mi trabajo está disponible para inspectores y técnicos de mantenimiento.");
        verifyNoInteractions(preventivos, incidencias, asignaciones, maquinas);
    }

    @Test
    @DisplayName("El resumen reúne indicadores, estados, gravedad y cargas de trabajo")
    void consultarResumen_devuelveIndicadoresDesglosesYCargasDeTrabajo() {
        when(preventivos.countByStatus(PreventiveStatus.PENDING)).thenReturn(1L);
        when(preventivos.countByStatus(PreventiveStatus.ASSIGNED)).thenReturn(2L);
        when(preventivos.countByStatus(PreventiveStatus.IN_PROGRESS)).thenReturn(3L);
        when(preventivos.countByStatus(PreventiveStatus.COMPLETED)).thenReturn(4L);
        when(preventivos.countByDueDateBeforeAndStatusNot(HOY, PreventiveStatus.COMPLETED)).thenReturn(5L);
        when(incidencias.countByAssignedTechnicianIsNullAndStatusNot(IncidentStatus.CLOSED)).thenReturn(6L);
        when(incidencias.countByStatus(IncidentStatus.OPEN)).thenReturn(7L);
        when(incidencias.countByStatus(IncidentStatus.ASSIGNED)).thenReturn(8L);
        when(incidencias.countByStatus(IncidentStatus.IN_PROGRESS)).thenReturn(9L);
        when(incidencias.countByStatus(IncidentStatus.RESOLVED)).thenReturn(10L);
        when(incidencias.countByStatus(IncidentStatus.CLOSED)).thenReturn(11L);
        prepararGravedad(IncidentSeverity.LOW, 12L);
        prepararGravedad(IncidentSeverity.MEDIUM, 13L);
        prepararGravedad(IncidentSeverity.HIGH, 14L);
        prepararGravedad(IncidentSeverity.CRITICAL, 15L);

        var inspector = mock(PreventiveRepository.InspectorPreventiveWorkload.class);
        when(inspector.getInspectorId()).thenReturn(21L);
        when(inspector.getName()).thenReturn("Ane");
        when(inspector.getLastName()).thenReturn("García");
        when(inspector.getAssignedCount()).thenReturn(2L);
        when(inspector.getInProgressCount()).thenReturn(3L);
        when(preventivos.findInspectorPreventiveWorkload(PreventiveStatus.ASSIGNED, PreventiveStatus.IN_PROGRESS))
                .thenReturn(List.of(inspector));

        var tecnico = mock(IncidentRepository.TechnicianIncidentWorkload.class);
        when(tecnico.getTechnicianId()).thenReturn(22L);
        when(tecnico.getName()).thenReturn("Iker");
        when(tecnico.getAssignedCount()).thenReturn(8L);
        when(tecnico.getInProgressCount()).thenReturn(9L);
        when(incidencias.findTechnicianIncidentWorkload(IncidentStatus.ASSIGNED, IncidentStatus.IN_PROGRESS))
                .thenReturn(List.of(tecnico));

        var resumen = servicio.getAdminDashboard();

        assertThat(resumen.unassignedPreventives()).isEqualTo(1);
        assertThat(resumen.overduePreventives()).isEqualTo(5);
        assertThat(resumen.unassignedIncidents()).isEqualTo(6);
        assertThat(resumen.severeIncidentsPendingClosure()).isEqualTo(29);
        assertThat(resumen.preventivesByStatus()).isEqualTo(new PreventivesByStatusResponse(1, 2, 3, 4));
        assertThat(resumen.incidentsByStatus()).isEqualTo(new IncidentsByStatusResponse(7, 8, 9, 10, 11));
        assertThat(resumen.incidentsBySeverity()).isEqualTo(new IncidentsBySeverityResponse(12, 13, 14, 15));
        assertThat(resumen.inspectorPreventiveWorkload())
                .containsExactly(new InspectorPreventiveWorkloadResponse(21, "Ane", "García", 2, 3));
        assertThat(resumen.technicianIncidentWorkload())
                .containsExactly(new TechnicianIncidentWorkloadResponse(22, "Iker", null, 8, 9));
    }

    @Test
    @DisplayName("El resumen vacío conserva todos sus indicadores y desgloses")
    void consultarResumen_sinRegistrosDevuelveCerosYListasVacias() {
        var resumen = servicio.getAdminDashboard();

        assertThat(resumen.unassignedPreventives()).isZero();
        assertThat(resumen.overduePreventives()).isZero();
        assertThat(resumen.unassignedIncidents()).isZero();
        assertThat(resumen.severeIncidentsPendingClosure()).isZero();
        assertThat(resumen.preventivesByStatus()).isEqualTo(new PreventivesByStatusResponse(0, 0, 0, 0));
        assertThat(resumen.incidentsByStatus()).isEqualTo(new IncidentsByStatusResponse(0, 0, 0, 0, 0));
        assertThat(resumen.incidentsBySeverity()).isEqualTo(new IncidentsBySeverityResponse(0, 0, 0, 0));
        assertThat(resumen.inspectorPreventiveWorkload()).isEmpty();
        assertThat(resumen.technicianIncidentWorkload()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("Los recuentos mensuales conservan doce meses, incluidos el actual y los vacíos")
    void consultarRecuentosMensuales_devuelveDoceMesesConElActualYConservaLosMesesVacios(boolean dePreventivos) {
        Instant inicioActual = inicio(MES_ACTUAL.atDay(1));
        Instant finActual = inicio(MES_ACTUAL.plusMonths(1).atDay(1));

        if (dePreventivos) {
            when(preventivos.countByCompletedAtGreaterThanEqualAndCompletedAtLessThan(inicioActual, finActual))
                    .thenReturn(4L);
            assertThat(servicio.getMonthlyCompletedPreventives())
                    .containsExactlyElementsOf(recuentosMensuales(MonthlyCompletedPreventivesResponse::new));
        } else {
            when(incidencias.countByClosedAtGreaterThanEqualAndClosedAtLessThan(inicioActual, finActual))
                    .thenReturn(4L);
            assertThat(servicio.getMonthlyClosedIncidents())
                    .containsExactlyElementsOf(recuentosMensuales(MonthlyClosedIncidentsResponse::new));
        }
    }

    @ParameterizedTest
    @EnumSource(ConsultaActividad.class)
    @DisplayName("Sin fechas se usa de lunes a viernes de la semana actual en la zona configurada")
    void consultarActividad_sinFechasUsaLaSemanaLaboralEnLaZonaConfigurada(ConsultaActividad consulta) {
        LocalDate lunes = LocalDate.of(2026, 12, 14);
        LocalDate viernes = LocalDate.of(2026, 12, 18);

        assertThat(consulta.consultar(servicio, null, null)).isEqualTo(consulta.respuestaVacia(lunes, viernes));
        verificarPeriodo(consulta, lunes, viernes);
    }

    @ParameterizedTest(name = "{0}, desde {1}, hasta {2}")
    @MethodSource("rangosInvalidos")
    @DisplayName("Los cuatro indicadores de actividad rechazan rangos incompletos o invertidos")
    void consultarActividad_rechazaUnaSolaFechaOUnRangoInvertido(
            ConsultaActividad consulta, LocalDate desde, LocalDate hasta, String mensaje
    ) {
        assertThatThrownBy(() -> consulta.consultar(servicio, desde, hasta))
                .isInstanceOf(InvalidDashboardDateRangeException.class)
                .hasMessage(mensaje);
        verifyNoInteractions(preventivos, incidencias, asignaciones, maquinas);
    }

    @ParameterizedTest(name = "{0}, mismo día: {1}")
    @CsvSource({"INCIDENCIAS,true", "INCIDENCIAS,false", "PREVENTIVOS,true", "PREVENTIVOS,false"})
    @DisplayName("Los dos recuentos semanales usan un rango inclusivo, incluso durante un cambio horario")
    void consultarActividad_conRangoExplicitoDevuelveLosDosRecuentosConLimitesInclusivos(
            ConsultaActividad consulta, boolean mismoDia
    ) {
        LocalDate desde = DIA_CAMBIO_HORARIO;
        LocalDate hasta = mismoDia ? desde : desde.plusDays(2);
        Instant inicio = Instant.parse("2026-03-28T23:00:00Z");
        Instant fin = mismoDia ? Instant.parse("2026-03-29T22:00:00Z") : Instant.parse("2026-03-31T22:00:00Z");

        if (consulta == ConsultaActividad.INCIDENCIAS) {
            when(incidencias.countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(inicio, fin)).thenReturn(7L);
            when(incidencias.countByClosedAtGreaterThanEqualAndClosedAtLessThan(inicio, fin)).thenReturn(3L);
            assertThat(servicio.getWeeklyIncidentActivity(desde, hasta))
                    .isEqualTo(new WeeklyIncidentActivityResponse(desde, hasta, 7, 3));
        } else {
            when(preventivos.countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(inicio, fin)).thenReturn(7L);
            when(preventivos.countByCompletedAtGreaterThanEqualAndCompletedAtLessThan(inicio, fin)).thenReturn(3L);
            assertThat(servicio.getWeeklyPreventiveActivity(desde, hasta))
                    .isEqualTo(new WeeklyPreventiveActivityResponse(desde, hasta, 7, 3));
        }
    }

    @ParameterizedTest
    @MethodSource("duracionesDeCierre")
    @DisplayName("La mediana ordena las duraciones, promedia si procede y redondea a dos decimales")
    void consultarTiempoDeCierre_calculaLaMedianaConUnNumeroParOImparDeCierres(
            List<Long> milisegundos, String minutosEsperados
    ) {
        var cierres = milisegundos.stream().map(DashboardServiceTest::cierre).toList();
        when(incidencias.findByClosedAtGreaterThanEqualAndClosedAtLessThan(inicio(HOY), inicio(HOY.plusDays(1))))
                .thenReturn(cierres);

        var respuesta = servicio.getIncidentClosureTime(HOY, HOY);

        assertThat(respuesta.from()).isEqualTo(HOY);
        assertThat(respuesta.to()).isEqualTo(HOY);
        assertThat(respuesta.closedCount()).isEqualTo(milisegundos.size());
        assertThat(respuesta.medianMinutes()).isEqualByComparingTo(minutosEsperados).hasScaleOf(2);
    }

    @Test
    @DisplayName("Sin incidencias cerradas la mediana es nula")
    void consultarTiempoDeCierre_sinCierresDevuelveMedianaNula() {
        assertThat(servicio.getIncidentClosureTime(HOY, HOY))
                .isEqualTo(ConsultaActividad.CIERRE.respuestaVacia(HOY, HOY));
        verificarPeriodo(ConsultaActividad.CIERRE, HOY, HOY);
    }

    @Test
    @DisplayName("El recuento por máquina conserva el orden e incluye una máquina sin incidencias")
    void consultarIncidenciasPorMaquina_conservaElOrdenEIncluyeMaquinasSinIncidencias() {
        var recuentos = List.of(maquinaConIncidencias(8L, 3L), maquinaConIncidencias(2L, 0L));
        when(incidencias.findMachinesByReportedIncidentCount(inicio(HOY), inicio(HOY.plusDays(1))))
                .thenReturn(recuentos);

        var respuesta = servicio.getMachineIncidentActivity(HOY, HOY);

        assertThat(respuesta.from()).isEqualTo(HOY);
        assertThat(respuesta.to()).isEqualTo(HOY);
        assertThat(respuesta.machines()).containsExactly(
                new MachineIncidentCountResponse(8, "MAQ-8", "Máquina 8", "Nave 1", 3),
                new MachineIncidentCountResponse(2, "MAQ-2", "Máquina 2", "Nave 1", 0)
        );
    }

    @Test
    @DisplayName("La previsión separa y ordena las asignaciones elegibles dentro del plazo")
    void consultarPrevision_separaLasAsignacionesPorElegibilidadYOrdenaLasListas() {
        var pagina = pagina(0);
        var candidatas = List.of(
                asignacion(10, HOY, true, MachineStatus.ACTIVE),
                asignacion(11, HOY.plusDays(6), true, MachineStatus.ACTIVE),
                asignacion(12, HOY.minusDays(1), true, MachineStatus.ACTIVE),
                asignacion(13, HOY.plusDays(1), true, MachineStatus.ACTIVE),
                asignacion(14, HOY.plusDays(7), true, MachineStatus.ACTIVE),
                asignacion(15, HOY, false, MachineStatus.ACTIVE),
                asignacion(16, HOY, true, MachineStatus.RETIRED)
        );
        when(asignaciones.findByActive(true, pagina))
                .thenReturn(new PageImpl<>(candidatas, pagina, candidatas.size()));

        var respuesta = servicio.getPreventiveGenerationForecast();

        assertThat(respuesta.from()).isEqualTo(HOY);
        assertThat(respuesta.to()).isEqualTo(HOY.plusDays(6));
        assertThat(respuesta.eligibleNow()).containsExactly(prevision(12, HOY.minusDays(1)), prevision(10, HOY));
        assertThat(respuesta.upcoming()).containsExactly(prevision(13, HOY.plusDays(1)), prevision(11, HOY.plusDays(6)));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("La previsión recorre todas las páginas y conserva las listas vacías sin candidatos")
    void consultarPrevision_recorreTodasLasPaginasYDevuelveListasVaciasSinCandidatos(boolean candidatoEnSegundaPagina) {
        var fueraDePlazo = asignacion(10, HOY.plusDays(7), true, MachineStatus.ACTIVE);
        var paginaInicial = pagina(0);
        var paginaSiguiente = pagina(1);
        var ultimo = fueraDePlazo;
        if (candidatoEnSegundaPagina) {
            ultimo = asignacion(11, HOY, true, MachineStatus.ACTIVE);
        }
        when(asignaciones.findByActive(true, paginaInicial))
                .thenReturn(new PageImpl<>(Collections.nCopies(100, fueraDePlazo), paginaInicial, 101));
        when(asignaciones.findByActive(true, paginaSiguiente))
                .thenReturn(new PageImpl<>(List.of(ultimo), paginaSiguiente, 101));

        var respuesta = servicio.getPreventiveGenerationForecast();

        if (candidatoEnSegundaPagina) {
            assertThat(respuesta.eligibleNow()).containsExactly(prevision(11, HOY));
        } else {
            assertThat(respuesta.eligibleNow()).isEmpty();
        }
        assertThat(respuesta.upcoming()).isEmpty();
        var orden = inOrder(asignaciones);
        orden.verify(asignaciones).findByActive(true, paginaInicial);
        orden.verify(asignaciones).findByActive(true, paginaSiguiente);
        orden.verifyNoMoreInteractions();
    }

    @Test
    @DisplayName("El cumplimiento usa la fecha local de finalización y redondea el porcentaje a tiempo")
    void consultarCumplimiento_clasificaLosVencimientosYRedondeaElPorcentaje() {
        LocalDate vencimiento = LocalDate.of(2026, 11, 15);
        var vencimientos = List.of(
                cumplimiento(vencimiento, Instant.parse("2026-11-15T22:59:59Z")),
                cumplimiento(vencimiento, Instant.parse("2026-11-15T23:00:00Z")),
                cumplimiento(vencimiento, null)
        );
        when(preventivos.findForMonthlyCompliance(LocalDate.of(2026, 11, 1), MES_ACTUAL.atDay(1), null, null))
                .thenReturn(vencimientos);

        var noviembre = servicio.getMonthlyPreventiveCompliance(null, null).getLast();

        assertThat(noviembre.month()).isEqualTo("2026-11");
        assertThat(noviembre.dueCount()).isEqualTo(3);
        assertThat(noviembre.completedOnTimeCount()).isEqualTo(1);
        assertThat(noviembre.completedLateCount()).isEqualTo(1);
        assertThat(noviembre.overdueIncompleteCount()).isEqualTo(1);
        assertThat(noviembre.onTimePercentage()).isEqualByComparingTo("33.33").hasScaleOf(2);
    }

    @ParameterizedTest
    @CsvSource(value = {"null,null", "11,null", "null,22", "11,22"}, nullValues = "null")
    @DisplayName("El cumplimiento conserva los doce meses completos y pasa ambos filtros a cada consulta")
    void consultarCumplimiento_excluyeElMesActualYAplicaLosFiltrosDeMaquinaYPlan(Long maquinaId, Long planId) {
        var mesesCompletos = servicio.getMonthlyPreventiveCompliance(maquinaId, planId);

        assertThat(mesesCompletos).hasSize(12).allSatisfy(mes -> {
            assertThat(mes.dueCount()).isZero();
            assertThat(mes.completedOnTimeCount()).isZero();
            assertThat(mes.completedLateCount()).isZero();
            assertThat(mes.overdueIncompleteCount()).isZero();
            assertThat(mes.onTimePercentage()).isNull();
        });
        YearMonth mesEsperado = MES_ACTUAL.minusMonths(12);
        var orden = inOrder(preventivos);
        for (var respuesta : mesesCompletos) {
            assertThat(respuesta.month()).isEqualTo(mesEsperado.toString());
            YearMonth siguiente = mesEsperado.plusMonths(1);
            orden.verify(preventivos).findForMonthlyCompliance(
                    mesEsperado.atDay(1), siguiente.atDay(1), maquinaId, planId
            );
            mesEsperado = siguiente;
        }
        orden.verifyNoMoreInteractions();
    }

    private void prepararGravedad(IncidentSeverity gravedad, long recuento) {
        when(incidencias.countBySeverityInAndStatusNot(EnumSet.of(gravedad), IncidentStatus.CLOSED))
                .thenReturn(recuento);
    }

    private void verificarPeriodo(ConsultaActividad consulta, LocalDate desde, LocalDate hasta) {
        Instant inicio = inicio(desde);
        Instant fin = inicio(hasta.plusDays(1));
        switch (consulta) {
            case INCIDENCIAS -> {
                verify(incidencias).countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(inicio, fin);
                verify(incidencias).countByClosedAtGreaterThanEqualAndClosedAtLessThan(inicio, fin);
            }
            case PREVENTIVOS -> {
                verify(preventivos).countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(inicio, fin);
                verify(preventivos).countByCompletedAtGreaterThanEqualAndCompletedAtLessThan(inicio, fin);
            }
            case CIERRE -> verify(incidencias).findByClosedAtGreaterThanEqualAndClosedAtLessThan(inicio, fin);
            case MAQUINAS -> verify(incidencias).findMachinesByReportedIncidentCount(inicio, fin);
        }
    }

    private static <T> List<T> recuentosMensuales(BiFunction<String, Long, T> fila) {
        return Stream.iterate(MES_ACTUAL.minusMonths(11), mes -> mes.plusMonths(1))
                .limit(12)
                .map(mes -> fila.apply(mes.toString(), MES_ACTUAL.equals(mes) ? 4L : 0L))
                .toList();
    }

    private static Stream<Arguments> rangosInvalidos() {
        String incompleto = "Indica las dos fechas del periodo: from y to.";
        String invertido = "La fecha inicial debe ser anterior o igual a la fecha final.";

        return Stream.of(ConsultaActividad.values()).flatMap(consulta -> Stream.of(
                arguments(consulta, HOY, null, incompleto),
                arguments(consulta, null, HOY, incompleto),
                arguments(consulta, HOY, HOY.minusDays(1), invertido)
        ));
    }

    private static Stream<Arguments> duracionesDeCierre() {
        return Stream.of(
                arguments(List.of(180_000L, 60_000L, 90_600L), "1.51"),
                arguments(List.of(240_000L, 1L, 90_600L, 60_000L), "1.26")
        );
    }

    private static IncidentRepository.IncidentClosureTimeRow cierre(long milisegundos) {
        var fila = mock(IncidentRepository.IncidentClosureTimeRow.class);
        Instant comunicado = inicio(HOY);
        when(fila.getCreatedAt()).thenReturn(comunicado);
        when(fila.getClosedAt()).thenReturn(comunicado.plusMillis(milisegundos));
        return fila;
    }

    private static IncidentRepository.MachineIncidentCount maquinaConIncidencias(long id, long recuento) {
        var fila = mock(IncidentRepository.MachineIncidentCount.class);
        when(fila.getMachineId()).thenReturn(id);
        when(fila.getAssetCode()).thenReturn("MAQ-" + id);
        when(fila.getMachineName()).thenReturn("Máquina " + id);
        when(fila.getLocation()).thenReturn("Nave 1");
        when(fila.getIncidentCount()).thenReturn(recuento);
        return fila;
    }

    private static PreventivePlanAssignment asignacion(
            long id, LocalDate elegibleDesde, boolean planActivo, MachineStatus estado
    ) {
        var plan = mock(PreventivePlan.class);
        when(plan.isActive()).thenReturn(planActivo);
        when(plan.getName()).thenReturn("Revisión");

        var maquina = mock(Machine.class);
        when(maquina.getStatus()).thenReturn(estado);
        when(maquina.getName()).thenReturn("Bomba");

        var asignacion = BeanUtils.instantiateClass(PreventivePlanAssignment.class);
        ReflectionTestUtils.setField(asignacion, "id", id);
        ReflectionTestUtils.setField(asignacion, "preventivePlan", plan);
        ReflectionTestUtils.setField(asignacion, "machine", maquina);
        ReflectionTestUtils.setField(asignacion, "noticeDays", 3);
        ReflectionTestUtils.setField(asignacion, "nextDueDate", elegibleDesde.plusDays(3));
        return asignacion;
    }

    private static PreventiveGenerationForecastItemResponse prevision(long id, LocalDate elegibleDesde) {
        return new PreventiveGenerationForecastItemResponse(
                id, "Bomba", "Revisión", elegibleDesde.plusDays(3), elegibleDesde
        );
    }

    private static PageRequest pagina(int numero) {
        return PageRequest.of(numero, 100, Sort.by("id"));
    }

    private static PreventiveRepository.PreventiveComplianceRow cumplimiento(LocalDate vencimiento, Instant finalizacion) {
        var fila = mock(PreventiveRepository.PreventiveComplianceRow.class);
        when(fila.getDueDate()).thenReturn(vencimiento);
        when(fila.getCompletedAt()).thenReturn(finalizacion);
        return fila;
    }

    private static Instant inicio(LocalDate fecha) {
        return fecha.atStartOfDay(ZONA).toInstant();
    }

    private enum ConsultaActividad {
        INCIDENCIAS, PREVENTIVOS, CIERRE, MAQUINAS;

        Object consultar(DashboardService servicio, LocalDate desde, LocalDate hasta) {
            return switch (this) {
                case INCIDENCIAS -> servicio.getWeeklyIncidentActivity(desde, hasta);
                case PREVENTIVOS -> servicio.getWeeklyPreventiveActivity(desde, hasta);
                case CIERRE -> servicio.getIncidentClosureTime(desde, hasta);
                case MAQUINAS -> servicio.getMachineIncidentActivity(desde, hasta);
            };
        }

        Object respuestaVacia(LocalDate desde, LocalDate hasta) {
            return switch (this) {
                case INCIDENCIAS -> new WeeklyIncidentActivityResponse(desde, hasta, 0, 0);
                case PREVENTIVOS -> new WeeklyPreventiveActivityResponse(desde, hasta, 0, 0);
                case CIERRE -> new IncidentClosureTimeResponse(desde, hasta, 0, null);
                case MAQUINAS -> new MachineIncidentActivityResponse(desde, hasta, List.of());
            };
        }
    }
}
