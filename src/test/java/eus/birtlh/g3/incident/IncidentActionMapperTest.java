package eus.birtlh.g3.incident;

import eus.birtlh.g3.incident.dto.IncidentActionResponse;
import eus.birtlh.g3.incident.mapper.IncidentActionMapper;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class IncidentActionMapperTest {

    private static final Instant FECHA = Instant.parse("2026-01-15T12:00:00Z");

    @Test
    @DisplayName("La actuación ACT devuelve el trabajo y el técnico como autor")
    void convertirActuacion_devuelveElCodigoElTrabajoLaFechaYElTecnicoComoAutor() {
        User tecnico = usuario(31L, "USR0000031", Role.ROLE_MAINTENANCE_TECHNICIAN);
        IncidentAction actuacion = new IncidentAction("ACT0000001", incidencia(), "Se sustituyó la válvula.", tecnico);
        ReflectionTestUtils.setField(actuacion, "id", 41L);
        ReflectionTestUtils.setField(actuacion, "createdAt", FECHA);

        IncidentActionResponse respuesta = IncidentActionMapper.toResponse(actuacion);

        assertThat(respuesta.id()).isEqualTo(41L);
        assertThat(respuesta.incidentId()).isEqualTo(11L);
        assertThat(respuesta.incidentActionCode()).isEqualTo("ACT0000001");
        assertThat(respuesta.type()).isEqualTo(IncidentActionType.WORK_PERFORMED);
        assertThat(respuesta.workPerformed()).isEqualTo("Se sustituyó la válvula.");
        assertThat(respuesta.createdAt()).isEqualTo(FECHA);
        assertThat(respuesta.recordedBy().userCode()).isEqualTo("USR0000031");
        assertThat(respuesta.performedByTechnician()).isEqualTo(respuesta.recordedBy());
    }

    @Test
    @DisplayName("El rechazo REJ devuelve el motivo y el inspector como autor y deja el técnico sin valor")
    void convertirRechazo_devuelveElMotivoYElInspectorComoAutorYDejaElTecnicoSinValor() {
        User inspector = usuario(21L, "USR0000021", Role.ROLE_INSPECTOR);
        IncidentAction rechazo = IncidentAction.resolutionRejected(
                "REJ0000001", incidencia(), "La pérdida de presión continúa.", inspector, FECHA
        );
        ReflectionTestUtils.setField(rechazo, "id", 42L);

        IncidentActionResponse respuesta = IncidentActionMapper.toResponse(rechazo);

        assertThat(respuesta.id()).isEqualTo(42L);
        assertThat(respuesta.incidentId()).isEqualTo(11L);
        assertThat(respuesta.incidentActionCode()).isEqualTo("REJ0000001");
        assertThat(respuesta.type()).isEqualTo(IncidentActionType.RESOLUTION_REJECTED);
        assertThat(respuesta.workPerformed()).isEqualTo("La pérdida de presión continúa.");
        assertThat(respuesta.createdAt()).isEqualTo(FECHA);
        assertThat(respuesta.recordedBy().userCode()).isEqualTo("USR0000021");
        assertThat(respuesta.performedByTechnician()).isNull();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("entradasInvalidas")
    @DisplayName("La conversión rechaza una entrada nula o sin ID")
    void convertirEntrada_rechazaUnaEntradaNulaOSinId(String caso, IncidentAction entrada, String mensaje) {
        assertThatThrownBy(() -> IncidentActionMapper.toResponse(entrada))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(mensaje);
    }

    private static Stream<Arguments> entradasInvalidas() {
        User tecnico = usuario(31L, "USR0000031", Role.ROLE_MAINTENANCE_TECHNICIAN);
        IncidentAction sinId = new IncidentAction("ACT0000001", incidencia(), "Se sustituyó la válvula.", tecnico);
        return Stream.of(
                arguments("Entrada nula", null, "La actuación es obligatoria."),
                arguments("Entrada sin ID", sinId, "La actuación debe tener un ID.")
        );
    }

    private static Incident incidencia() {
        Incident incidencia = mock(Incident.class);
        when(incidencia.getId()).thenReturn(11L);
        return incidencia;
    }

    private static User usuario(long id, String codigo, Role rol) {
        User usuario = mock(User.class);
        when(usuario.getId()).thenReturn(id);
        when(usuario.getUserCode()).thenReturn(codigo);
        when(usuario.getRole()).thenReturn(rol);
        return usuario;
    }
}
