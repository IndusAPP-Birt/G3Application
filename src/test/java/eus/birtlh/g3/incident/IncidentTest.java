package eus.birtlh.g3.incident;

import eus.birtlh.g3.preventive.Preventive;
import eus.birtlh.g3.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class IncidentTest {

    private static final String CODIGO = "INC0000001";
    private static final String DESCRIPCION = "La bomba pierde presión.";
    private static final String MOTIVO_RECHAZO = "La pérdida de presión continúa.";

    private Preventive preventivo;
    private User comunicador;
    private User tecnico;
    private Incident incidencia;

    @BeforeEach
    void prepararIncidencia() {
        preventivo = mock(Preventive.class);
        comunicador = mock(User.class);
        tecnico = mock(User.class);
        incidencia = new Incident(CODIGO, preventivo, DESCRIPCION, IncidentSeverity.HIGH, comunicador);
    }

    @Test
    @DisplayName("La incidencia se crea abierta, sin técnico y con el comunicador como responsable")
    void crearIncidencia_iniciaAbiertaYSinTecnicoYConElComunicadorComoResponsable() {
        assertThat(incidencia.getIncidentCode()).isEqualTo(CODIGO);
        assertThat(incidencia.getPreventive()).isSameAs(preventivo);
        assertThat(incidencia.getDescription()).isEqualTo(DESCRIPCION);
        assertThat(incidencia.getSeverity()).isEqualTo(IncidentSeverity.HIGH);
        assertThat(incidencia.getStatus()).isEqualTo(IncidentStatus.OPEN);
        assertThat(incidencia.getReportedByInspector()).isSameAs(comunicador);
        assertThat(incidencia.getResponsibleInspector()).isSameAs(comunicador);
        assertThat(incidencia.getAssignedTechnician()).isNull();
        assertThat(incidencia.getAssignedAt()).isNull();
    }

    @Test
    @DisplayName("La asignación registra el técnico y la fecha y pasa a asignada")
    void asignarTecnico_cambiaElEstadoAAsignadaYRegistraLaFecha() {
        incidencia.assignTechnician(tecnico);

        assertThat(incidencia.getAssignedTechnician()).isSameAs(tecnico);
        assertThat(incidencia.getAssignedAt()).isNotNull();
        assertThat(incidencia.getStatus()).isEqualTo(IncidentStatus.ASSIGNED);
        assertThat(incidencia.getStartedAt()).isNull();
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = IncidentStatus.class, names = {"ASSIGNED", "IN_PROGRESS"})
    @DisplayName("La reasignación registra al nuevo técnico y conserva el estado y la fecha de inicio")
    void reasignarTecnico_conservaElEstadoYLaFechaDeInicio(IncidentStatus estado) {
        incidencia.assignTechnician(tecnico);
        if (estado == IncidentStatus.IN_PROGRESS) {
            incidencia.start();
        }
        Instant inicio = incidencia.getStartedAt();
        Instant asignacionAnterior = Instant.parse("2000-01-01T00:00:00Z");
        ReflectionTestUtils.setField(incidencia, "assignedAt", asignacionAnterior);
        User nuevoTecnico = mock(User.class);

        incidencia.reassignTechnician(nuevoTecnico);

        assertThat(incidencia.getAssignedTechnician()).isSameAs(nuevoTecnico);
        assertThat(incidencia.getAssignedAt()).isAfter(asignacionAnterior);
        assertThat(incidencia.getStartedAt()).isEqualTo(inicio);
        assertThat(incidencia.getStatus()).isEqualTo(estado);
    }

    @Test
    @DisplayName("El traspaso cambia el responsable y conserva el comunicador y el técnico")
    void reasignarInspectorResponsable_conservaElComunicadorOriginalYElTecnico() {
        incidencia.assignTechnician(tecnico);
        Instant asignacion = incidencia.getAssignedAt();
        User nuevoResponsable = mock(User.class);

        incidencia.reassignResponsibleInspector(nuevoResponsable);

        assertThat(incidencia.getResponsibleInspector()).isSameAs(nuevoResponsable);
        assertThat(incidencia.getReportedByInspector()).isSameAs(comunicador);
        assertThat(incidencia.getAssignedTechnician()).isSameAs(tecnico);
        assertThat(incidencia.getAssignedAt()).isEqualTo(asignacion);
        assertThat(incidencia.getStatus()).isEqualTo(IncidentStatus.ASSIGNED);
    }

    @Test
    @DisplayName("El inicio registra la fecha y pasa la incidencia a en progreso")
    void iniciarIncidencia_cambiaElEstadoAEnProgresoYRegistraLaFecha() {
        incidencia.assignTechnician(tecnico);

        incidencia.start();

        assertThat(incidencia.getStartedAt()).isNotNull();
        assertThat(incidencia.getStatus()).isEqualTo(IncidentStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("La nueva resolución registra la fecha y limpia el rechazo vigente")
    void resolverIncidencia_registraLaResolucionYLimpiaElRechazoVigente() {
        resolverIncidenciaAsignada();
        incidencia.rejectResolution(MOTIVO_RECHAZO);

        incidencia.resolve();

        assertThat(incidencia.getResolvedAt()).isNotNull();
        assertThat(incidencia.getStatus()).isEqualTo(IncidentStatus.RESOLVED);
        assertThat(incidencia.getResolutionRejectedReason()).isNull();
        assertThat(incidencia.getResolutionRejectedAt()).isNull();
    }

    @Test
    @DisplayName("El rechazo devuelve la incidencia a en progreso y conserva el técnico y el inicio")
    void rechazarResolucion_devuelveLaIncidenciaAEnProgresoYConservaElTecnicoYElInicio() {
        resolverIncidenciaAsignada();
        Instant inicio = incidencia.getStartedAt();

        incidencia.rejectResolution(MOTIVO_RECHAZO);

        assertThat(incidencia.getStatus()).isEqualTo(IncidentStatus.IN_PROGRESS);
        assertThat(incidencia.getResolvedAt()).isNull();
        assertThat(incidencia.getResolutionRejectedReason()).isEqualTo(MOTIVO_RECHAZO);
        assertThat(incidencia.getResolutionRejectedAt()).isNotNull();
        assertThat(incidencia.getAssignedTechnician()).isSameAs(tecnico);
        assertThat(incidencia.getStartedAt()).isEqualTo(inicio);
    }

    @Test
    @DisplayName("El cierre registra su fecha y conserva la fecha de resolución")
    void cerrarIncidencia_registraLaFechaDeCierreYConservaLaResolucion() {
        resolverIncidenciaAsignada();
        Instant resolucion = incidencia.getResolvedAt();

        incidencia.close();

        assertThat(incidencia.getStatus()).isEqualTo(IncidentStatus.CLOSED);
        assertThat(incidencia.getClosedAt()).isNotNull();
        assertThat(incidencia.getResolvedAt()).isEqualTo(resolucion);
    }

    private void resolverIncidenciaAsignada() {
        incidencia.assignTechnician(tecnico);
        incidencia.start();
        incidencia.resolve();
    }
}
