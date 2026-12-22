package eus.birtlh.g3.preventive;

import eus.birtlh.g3.machine.Machine;
import eus.birtlh.g3.preventive.repository.PreventivePlanAssignmentRepository;
import eus.birtlh.g3.preventive.repository.PreventivePlanRepository;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import eus.birtlh.g3.user.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static eus.birtlh.g3.preventive.PreventiveTestData.VENCIMIENTO;

@ActiveProfiles("test")
@DataJpaTest(showSql = false, properties = "spring.sql.init.mode=never")
abstract class PreventivePersistenceSupport {

    static final PageRequest LISTADO = pagina(0, 20);

    @Autowired
    EntityManager entityManager;
    @Autowired
    PreventivePlanRepository planes;
    @Autowired
    PreventivePlanAssignmentRepository asignaciones;
    @Autowired
    PreventiveRepository preventivos;
    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void cargarMaquinasYUsuarios() {
        PreventiveTestData.cargarMaquinasYUsuarios(jdbc);
    }

    static PageRequest pagina(int numero, int tamano) {
        return PageRequest.of(numero, tamano, Sort.by("id").descending());
    }

    User usuario(long id) {
        return entityManager.getReference(User.class, id);
    }

    PreventivePlan plan(String codigo, String nombre) {
        return planes.save(new PreventivePlan(codigo, nombre, "Medir la presión."));
    }

    PreventivePlanAssignment asignacion(String codigo, PreventivePlan plan, long maquina) {
        return asignaciones.save(new PreventivePlanAssignment(codigo, plan,
                entityManager.getReference(Machine.class, maquina), 30, 5, VENCIMIENTO));
    }

    Preventive preventivo(String codigo, PreventivePlanAssignment asignacion, LocalDate vencimiento) {
        return preventivos.save(new Preventive(codigo, asignacion, vencimiento));
    }
}
