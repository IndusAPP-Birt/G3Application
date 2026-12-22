package eus.birtlh.g3.incident;

import eus.birtlh.g3.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class IncidentActionTest {

    @Test
    @DisplayName("La actuación conserva el código, el trabajo, la incidencia y el técnico que la registra")
    void crearActuacion_conservaElCodigoElTrabajoLaIncidenciaYElAutor() {
        Incident incidencia = mock(Incident.class);
        User tecnico = mock(User.class);
        String trabajo = "Se sustituyó la válvula de la bomba.";

        IncidentAction actuacion = new IncidentAction("ACT0000001", incidencia, trabajo, tecnico);

        assertThat(actuacion.getIncidentActionCode()).isEqualTo("ACT0000001");
        assertThat(actuacion.getType()).isEqualTo(IncidentActionType.WORK_PERFORMED);
        assertThat(actuacion.getWorkPerformed()).isEqualTo(trabajo);
        assertThat(actuacion.getIncident()).isSameAs(incidencia);
        assertThat(actuacion.getRecordedBy()).isSameAs(tecnico);
    }

    @Test
    @DisplayName("La entrada de rechazo conserva el código, el motivo, el inspector y la fecha del rechazo")
    void crearRechazo_conservaElCodigoElMotivoElInspectorYLaFechaDelRechazo() {
        Incident incidencia = mock(Incident.class);
        User inspector = mock(User.class);
        String motivo = "La pérdida de presión continúa.";
        Instant rechazadoEn = Instant.parse("2026-01-15T12:00:00Z");

        IncidentAction rechazo = IncidentAction.resolutionRejected("REJ0000001", incidencia, motivo, inspector, rechazadoEn);

        assertThat(rechazo.getIncidentActionCode()).isEqualTo("REJ0000001");
        assertThat(rechazo.getType()).isEqualTo(IncidentActionType.RESOLUTION_REJECTED);
        assertThat(rechazo.getWorkPerformed()).isEqualTo(motivo);
        assertThat(rechazo.getIncident()).isSameAs(incidencia);
        assertThat(rechazo.getRecordedBy()).isSameAs(inspector);
        assertThat(rechazo.getCreatedAt()).isEqualTo(rechazadoEn);
    }
}
