package eus.birtlh.g3.notification;

import eus.birtlh.g3.incident.Incident;
import eus.birtlh.g3.incident.IncidentSeverity;
import eus.birtlh.g3.machine.Machine;
import eus.birtlh.g3.preventive.Preventive;
import eus.birtlh.g3.preventive.PreventivePlanAssignment;
import eus.birtlh.g3.user.User;

import java.time.LocalDate;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

public final class NotificationFixtures {

    public static final String CODIGO_INCIDENCIA = "INC0000001";
    public static final String CODIGO_PREVENTIVO = "PRV0000001";
    public static final String CODIGO_PATRIMONIAL = "BOM-001";
    public static final String NOMBRE_MAQUINA = "Bomba hidráulica";
    public static final String DESCRIPCION = "La bomba pierde presión.";
    public static final String PLAN = "Revisión mensual";
    public static final LocalDate VENCIMIENTO = LocalDate.of(2026, 1, 15);

    private NotificationFixtures() {
    }

    public static User usuario(String nombre, String apellidos, String correo) {
        User usuario = mock(User.class);
        lenient().when(usuario.getName()).thenReturn(nombre);
        lenient().when(usuario.getLastName()).thenReturn(apellidos);
        lenient().when(usuario.getEmail()).thenReturn(correo);
        return usuario;
    }

    public static Incident incidencia() {
        Preventive preventivo = preventivo(null);
        Incident incidencia = mock(Incident.class);
        lenient().when(incidencia.getIncidentCode()).thenReturn(CODIGO_INCIDENCIA);
        lenient().when(incidencia.getDescription()).thenReturn(DESCRIPCION);
        lenient().when(incidencia.getSeverity()).thenReturn(IncidentSeverity.HIGH);
        lenient().when(incidencia.getPreventive()).thenReturn(preventivo);
        return incidencia;
    }

    public static Preventive preventivo(User administrador) {
        Machine maquina = mock(Machine.class);
        lenient().when(maquina.getAssetCode()).thenReturn(CODIGO_PATRIMONIAL);
        lenient().when(maquina.getName()).thenReturn(NOMBRE_MAQUINA);
        PreventivePlanAssignment asignacion = mock(PreventivePlanAssignment.class);
        lenient().when(asignacion.getMachine()).thenReturn(maquina);
        Preventive preventivo = mock(Preventive.class);
        lenient().when(preventivo.getPreventivePlanAssignment()).thenReturn(asignacion);
        lenient().when(preventivo.getPreventiveCode()).thenReturn(CODIGO_PREVENTIVO);
        lenient().when(preventivo.getPlanName()).thenReturn(PLAN);
        lenient().when(preventivo.getDueDate()).thenReturn(VENCIMIENTO);
        lenient().when(preventivo.getAssignedByAdministrator()).thenReturn(administrador);
        return preventivo;
    }
}
