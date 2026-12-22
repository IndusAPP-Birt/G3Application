package eus.birtlh.g3.incident;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.incident.dto.IncidentActionResponse;
import eus.birtlh.g3.incident.dto.IncidentDetailResponse;
import eus.birtlh.g3.incident.dto.IncidentResponse;
import eus.birtlh.g3.incident.mapper.IncidentMapper;
import eus.birtlh.g3.machine.Machine;
import eus.birtlh.g3.machine.MachineStatus;
import eus.birtlh.g3.preventive.Preventive;
import eus.birtlh.g3.preventive.PreventivePlan;
import eus.birtlh.g3.preventive.PreventivePlanAssignment;
import eus.birtlh.g3.preventive.PreventiveStatus;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class IncidentMapperTest {

    private static final Instant CREACION = Instant.parse("2026-01-15T10:00:00Z");
    private static final Instant ASIGNACION = CREACION.plusSeconds(60);
    private static final Instant INICIO = ASIGNACION.plusSeconds(60);
    private static final Instant RECHAZO = INICIO.plusSeconds(60);
    private static final Instant RESOLUCION = RECHAZO.plusSeconds(60);
    private static final Instant CIERRE = RESOLUCION.plusSeconds(60);
    private static final String MOTIVO = "La pérdida de presión continúa.";

    private Incident incidencia;
    private User responsable;
    private User tecnico;

    @BeforeEach
    void prepararIncidencia() {
        User comunicador = usuario(21L, "USR0000021", Role.ROLE_INSPECTOR);
        responsable = usuario(22L, "USR0000022", Role.ROLE_INSPECTOR);
        tecnico = usuario(31L, "USR0000031", Role.ROLE_MAINTENANCE_TECHNICIAN);
        incidencia = new Incident(
                "INC0000001", preventivo(), "La bomba pierde presión.", IncidentSeverity.HIGH, comunicador
        );
        ReflectionTestUtils.setField(incidencia, "id", 1L);
    }

    @Test
    @DisplayName("La respuesta identifica el preventivo y distingue al comunicador, al responsable y al técnico")
    void convertirIncidencia_devuelveElPreventivoLosInspectoresYElTecnicoSiEstaAsignado() {
        IncidentResponse sinTecnico = IncidentMapper.toResponse(incidencia);
        assertThat(sinTecnico.assignedTechnician()).isNull();

        incidencia.reassignResponsibleInspector(responsable);
        incidencia.assignTechnician(tecnico);
        IncidentResponse respuesta = IncidentMapper.toResponse(incidencia);

        assertThat(respuesta.id()).isEqualTo(1L);
        assertThat(respuesta.incidentCode()).isEqualTo("INC0000001");
        assertThat(respuesta.description()).isEqualTo("La bomba pierde presión.");
        assertThat(respuesta.preventive().id()).isEqualTo(11L);
        assertThat(respuesta.preventive().preventiveCode()).isEqualTo("PRV0000011");
        assertThat(respuesta.reportedByInspector().userCode()).isEqualTo("USR0000021");
        assertThat(respuesta.responsibleInspector().userCode()).isEqualTo("USR0000022");
        assertThat(respuesta.assignedTechnician().userCode()).isEqualTo("USR0000031");
    }

    @Test
    @DisplayName("La respuesta conserva los catálogos y las fechas del rechazo y del cierre")
    void convertirIncidencia_conservaElEstadoLaGravedadYLasFechasDelCiclo() {
        incidencia.assignTechnician(tecnico);
        incidencia.start();
        incidencia.resolve();
        incidencia.rejectResolution(MOTIVO);
        ReflectionTestUtils.setField(incidencia, "createdAt", CREACION);
        ReflectionTestUtils.setField(incidencia, "assignedAt", ASIGNACION);
        ReflectionTestUtils.setField(incidencia, "startedAt", INICIO);
        ReflectionTestUtils.setField(incidencia, "resolutionRejectedAt", RECHAZO);
        ReflectionTestUtils.setField(incidencia, "updatedAt", RECHAZO);

        IncidentResponse rechazada = IncidentMapper.toResponse(incidencia);

        assertThat(rechazada.severity()).isEqualTo(new CatalogOptionResponse("HIGH", "Alta"));
        assertThat(rechazada.status()).isEqualTo(new CatalogOptionResponse("IN_PROGRESS", "En progreso"));
        assertThat(rechazada.createdAt()).isEqualTo(CREACION);
        assertThat(rechazada.assignedAt()).isEqualTo(ASIGNACION);
        assertThat(rechazada.startedAt()).isEqualTo(INICIO);
        assertThat(rechazada.updatedAt()).isEqualTo(RECHAZO);
        assertThat(rechazada.resolutionRejectedAt()).isEqualTo(RECHAZO);
        assertThat(rechazada.resolutionRejectedReason()).isEqualTo(MOTIVO);
        assertThat(rechazada.resolvedAt()).isNull();
        assertThat(rechazada.closedAt()).isNull();

        incidencia.resolve();
        incidencia.close();
        ReflectionTestUtils.setField(incidencia, "resolvedAt", RESOLUCION);
        ReflectionTestUtils.setField(incidencia, "closedAt", CIERRE);
        ReflectionTestUtils.setField(incidencia, "updatedAt", CIERRE);

        IncidentResponse cerrada = IncidentMapper.toResponse(incidencia);

        assertThat(cerrada.status()).isEqualTo(new CatalogOptionResponse("CLOSED", "Cerrada"));
        assertThat(cerrada.resolvedAt()).isEqualTo(RESOLUCION);
        assertThat(cerrada.closedAt()).isEqualTo(CIERRE);
        assertThat(cerrada.updatedAt()).isEqualTo(CIERRE);
        assertThat(cerrada.resolutionRejectedAt()).isNull();
        assertThat(cerrada.resolutionRejectedReason()).isNull();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Incidencia nula, , La incidencia es obligatoria.",
            "Sin ID, id, La incidencia debe tener un ID.",
            "Sin estado, status, El estado de la incidencia es obligatorio.",
            "Sin gravedad, severity, La gravedad de la incidencia es obligatoria."
    })
    @DisplayName("La respuesta rechaza incidencias nulas, sin ID, sin estado o sin gravedad")
    void convertirIncidencia_rechazaEntidadesNulasSinIdSinEstadoOSinGravedad(
            String caso, String campo, String mensaje
    ) {
        Incident entrada = campo == null ? null : incidencia;
        if (campo != null) {
            ReflectionTestUtils.setField(incidencia, campo, null);
        }

        assertThatThrownBy(() -> IncidentMapper.toResponse(entrada))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(mensaje);
    }

    @Test
    @DisplayName("El detalle conserva el orden recibido y admite un historial vacío")
    void convertirDetalle_conservaElOrdenRecibidoYAdmiteUnHistorialVacio() {
        IncidentAction trabajo = new IncidentAction("ACT0000001", incidencia, "Se revisó la válvula.", tecnico);
        ReflectionTestUtils.setField(trabajo, "id", 41L);
        ReflectionTestUtils.setField(trabajo, "createdAt", INICIO);
        IncidentAction rechazo = IncidentAction.resolutionRejected("REJ0000001", incidencia, MOTIVO, responsable, RECHAZO);
        ReflectionTestUtils.setField(rechazo, "id", 42L);

        IncidentDetailResponse detalle = IncidentMapper.toDetailResponse(incidencia, List.of(rechazo, trabajo));

        assertThat(detalle.incidentCode()).isEqualTo("INC0000001");
        assertThat(detalle.incidentActions()).extracting(IncidentActionResponse::incidentActionCode)
                .containsExactly("REJ0000001", "ACT0000001");
        assertThat(IncidentMapper.toDetailResponse(incidencia, List.of()).incidentActions()).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("historialesInvalidos")
    @DisplayName("El detalle rechaza una lista nula y las entradas nulas o sin ID")
    void convertirDetalle_rechazaUnHistorialNuloOConEntradasInvalidas(
            String caso, List<IncidentAction> historial, String mensaje
    ) {
        assertThatThrownBy(() -> IncidentMapper.toDetailResponse(incidencia, historial))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(mensaje);
    }

    private static Stream<Arguments> historialesInvalidos() {
        Incident incidencia = mock(Incident.class);
        when(incidencia.getId()).thenReturn(1L);
        User tecnico = usuario(31L, "USR0000031", Role.ROLE_MAINTENANCE_TECHNICIAN);
        IncidentAction sinId = new IncidentAction("ACT0000001", incidencia, "Se revisó la válvula.", tecnico);
        return Stream.of(
                arguments("Lista nula", null, "Las actuaciones de la incidencia son obligatorias."),
                arguments("Entrada nula", Collections.singletonList(null), "La actuación es obligatoria."),
                arguments("Entrada sin ID", List.of(sinId), "La actuación debe tener un ID.")
        );
    }

    private static User usuario(long id, String codigo, Role rol) {
        User usuario = mock(User.class);
        when(usuario.getId()).thenReturn(id);
        when(usuario.getUserCode()).thenReturn(codigo);
        when(usuario.getRole()).thenReturn(rol);
        return usuario;
    }

    private static Preventive preventivo() {
        Machine maquina = mock(Machine.class);
        when(maquina.getId()).thenReturn(51L);
        when(maquina.getStatus()).thenReturn(MachineStatus.ACTIVE);
        PreventivePlan plan = mock(PreventivePlan.class);
        when(plan.getId()).thenReturn(52L);
        PreventivePlanAssignment asignacion = mock(PreventivePlanAssignment.class);
        when(asignacion.getId()).thenReturn(53L);
        when(asignacion.getMachine()).thenReturn(maquina);
        when(asignacion.getPreventivePlan()).thenReturn(plan);
        Preventive preventivo = mock(Preventive.class);
        when(preventivo.getId()).thenReturn(11L);
        when(preventivo.getPreventiveCode()).thenReturn("PRV0000011");
        when(preventivo.getPreventivePlanAssignment()).thenReturn(asignacion);
        when(preventivo.getStatus()).thenReturn(PreventiveStatus.PENDING);
        return preventivo;
    }
}
