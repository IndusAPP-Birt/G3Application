package eus.birtlh.g3.preventive;

import eus.birtlh.g3.machine.Machine;
import eus.birtlh.g3.machine.MachineStatus;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.User;
import org.springframework.beans.BeanUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;

final class PreventiveTestData {

    static final Instant FECHA = Instant.parse("2026-01-15T10:00:00Z");
    static final LocalDate VENCIMIENTO = LocalDate.of(2026, 2, 1);
    static final String TRABAJO = "Se comprobó la presión.";
    static final String INSPECTOR = "ane@example.com";
    static final String ADMINISTRADOR = "admin@example.com";
    static final String ANE = "ane.preventive@example.com";
    static final String LEIRE = "leire.preventive@example.com";
    static final String ADMIN = "admin.preventive@example.com";
    static final String OTRO_ADMIN = "otro.admin.preventive@example.com";

    private PreventiveTestData() {
    }

    static PreventivePlan plan() {
        return datosPersistidos(new PreventivePlan("PLN0000001", "Revisión", "Comprobar la presión."), 1L);
    }

    static Machine maquina(MachineStatus estado) {
        Machine maquina = BeanUtils.instantiateClass(Machine.class);
        ReflectionTestUtils.setField(maquina, "assetCode", "BOM-001");
        ReflectionTestUtils.setField(maquina, "name", "Bomba");
        ReflectionTestUtils.setField(maquina, "status", estado);
        ReflectionTestUtils.setField(maquina, "commissionedAt", LocalDate.of(2020, 1, 1));
        return datosPersistidos(maquina, 2L);
    }

    static PreventivePlanAssignment asignacion() {
        return datosPersistidos(new PreventivePlanAssignment(
                "PPA0000001", plan(), maquina(MachineStatus.ACTIVE), 30, 5, VENCIMIENTO
        ), 3L);
    }

    static Preventive preventivo() {
        return datosPersistidos(new Preventive("PRV0000001", asignacion(), VENCIMIENTO), 4L);
    }

    static User usuario(long id, String correo, Role rol, boolean habilitado) {
        User usuario = BeanUtils.instantiateClass(User.class);
        ReflectionTestUtils.setField(usuario, "userCode", "USR%07d".formatted(id));
        ReflectionTestUtils.setField(usuario, "name", "Persona " + id);
        ReflectionTestUtils.setField(usuario, "email", correo);
        ReflectionTestUtils.setField(usuario, "role", rol);
        ReflectionTestUtils.setField(usuario, "enabled", habilitado);
        return datosPersistidos(usuario, id);
    }

    static <T> T datosPersistidos(T entidad, long id) {
        ReflectionTestUtils.setField(entidad, "id", id);
        ReflectionTestUtils.setField(entidad, "createdAt", FECHA);
        ReflectionTestUtils.setField(entidad, "updatedAt", FECHA);
        return entidad;
    }

    static void cargarMaquinasYUsuarios(JdbcTemplate jdbc) {
        for (long id : new long[]{101, 102}) {
            jdbc.update("""
                    INSERT INTO machines (id, asset_code, name, commissioned_at, status, created_at, updated_at)
                    VALUES (?, ?, 'Bomba', DATE '2020-01-01', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """, id, "BOM-" + id);
        }
        guardarUsuario(jdbc, 201, ANE, "ROLE_INSPECTOR");
        guardarUsuario(jdbc, 202, LEIRE, "ROLE_INSPECTOR");
        guardarUsuario(jdbc, 203, ADMIN, "ROLE_ADMINISTRATOR");
        guardarUsuario(jdbc, 204, OTRO_ADMIN, "ROLE_ADMINISTRATOR");
    }

    private static void guardarUsuario(JdbcTemplate jdbc, long id, String correo, String rol) {
        jdbc.update("""
                INSERT INTO users (id, user_code, name, email, password_hash, role, enabled, created_at, updated_at)
                VALUES (?, ?, 'Persona', ?, 'hash-de-prueba', ?, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """, id, "USR%07d".formatted(id), correo, rol);
    }
}
