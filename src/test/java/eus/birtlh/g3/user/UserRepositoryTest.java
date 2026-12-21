package eus.birtlh.g3.user;

import eus.birtlh.g3.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;

import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static eus.birtlh.g3.user.Role.ROLE_MAINTENANCE_TECHNICIAN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ActiveProfiles("test")
@DataJpaTest(showSql = false, properties = "spring.sql.init.mode=never")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("El alta asigna un ID y registra las fechas iniciales")
    void guardarUsuario_asignaIdYRegistraLasFechasIniciales() {
        User user = guardarUsuario("USR0000001", "ane@example.com", ROLE_INSPECTOR, true);

        assertThat(user.getId()).isNotNull();
        entityManager.clear();

        User guardado = userRepository.findById(user.getId()).orElseThrow();
        assertThat(guardado.getCreatedAt()).isNotNull();
        assertThat(guardado.getUpdatedAt()).isEqualTo(guardado.getCreatedAt());
    }

    @Test
    @DisplayName("La actualización conserva la fecha de creación y el código funcional")
    void actualizarUsuario_persisteElCambioYConservaLaFechaDeCreacionYElCodigo() {
        User user = guardarUsuario("USR0000001", "ane@example.com", ROLE_INSPECTOR, true);
        Long id = user.getId();

        // Fija una fecha anterior para comprobar el cambio sin depender de la precisión del reloj.
        Instant actualizacionAnterior = Instant.parse("2000-01-01T00:00:00Z");
        entityManager.createQuery("update User u set u.updatedAt = :instante where u.id = :id")
                .setParameter("instante", actualizacionAnterior)
                .setParameter("id", id)
                .executeUpdate();
        entityManager.clear();

        User antes = userRepository.findById(id).orElseThrow();
        Instant fechaDeCreacion = antes.getCreatedAt();
        String codigo = antes.getUserCode();
        antes.changeName("Leire");
        userRepository.flush();
        entityManager.clear();

        User despues = userRepository.findById(id).orElseThrow();
        assertThat(despues.getName()).isEqualTo("Leire");
        assertThat(despues.getUserCode()).isEqualTo(codigo);
        assertThat(despues.getCreatedAt()).isEqualTo(fechaDeCreacion);
        assertThat(despues.getUpdatedAt()).isAfter(actualizacionAnterior);
    }

    @Test
    @DisplayName("La base de datos rechaza un correo duplicado")
    void guardarUsuario_rechazaUnCorreoDuplicado() {
        guardarUsuario("USR0000001", "ane@example.com", ROLE_INSPECTOR, true);

        assertThatThrownBy(() -> guardarUsuario("USR0000002", "ane@example.com", ROLE_INSPECTOR, true))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("La base de datos rechaza un código funcional duplicado")
    void guardarUsuario_rechazaUnCodigoFuncionalDuplicado() {
        guardarUsuario("USR0000001", "ane@example.com", ROLE_INSPECTOR, true);

        assertThatThrownBy(() -> guardarUsuario("USR0000001", "leire@example.com", ROLE_INSPECTOR, true))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("La búsqueda por correo admite fragmentos e ignora las mayúsculas")
    void buscarPorCorreo_encuentraCoincidenciasParcialesSinDistinguirMayusculas() {
        User ane = guardarUsuario("USR0000001", "ane.garcia@example.com", ROLE_INSPECTOR, true);
        User iker = guardarUsuario("USR0000002", "iker.garcia@example.com", ROLE_INSPECTOR, true);
        guardarUsuario("USR0000003", "leire.lopez@example.com", ROLE_INSPECTOR, true);

        assertThat(userRepository.findByEmailContainingIgnoreCase("GARCIA", Pageable.unpaged()).getContent())
                .extracting(User::getId)
                .containsExactlyInAnyOrder(ane.getId(), iker.getId());
    }

    @Test
    @DisplayName("La búsqueda por código admite fragmentos en minúsculas y pagina por ID descendente")
    void buscarPorCodigo_devuelveCoincidenciasParcialesPaginadas() {
        User ane = guardarUsuario("USR0000001", "ane@example.com", ROLE_INSPECTOR, true);
        User iker = guardarUsuario("USR0000002", "iker@example.com", ROLE_INSPECTOR, true);
        guardarUsuario("USR1234567", "leire@example.com", ROLE_INSPECTOR, true);
        PageRequest solicitud = PageRequest.of(0, 1, Sort.by("id").descending());

        Page<User> primera = userRepository.findByUserCodeContainingIgnoreCase("usr000", solicitud);
        Page<User> segunda = userRepository.findByUserCodeContainingIgnoreCase("usr000", solicitud.next());

        assertThat(primera.getTotalElements()).isEqualTo(2);
        assertThat(primera.getContent()).extracting(User::getId).containsExactly(iker.getId());
        assertThat(segunda.getContent()).extracting(User::getId).containsExactly(ane.getId());
    }

    @Test
    @DisplayName("El filtro por estado separa cuentas habilitadas y deshabilitadas")
    void buscarPorEstado_devuelveSoloUsuariosConLaHabilitacionSolicitada() {
        guardarUsuariosParaFiltros();

        assertThat(userRepository.findByEnabled(true, Pageable.unpaged()).getContent())
                .extracting(User::getUserCode)
                .containsExactlyInAnyOrder("USR0000001", "USR0000003");
        assertThat(userRepository.findByEnabled(false, Pageable.unpaged()).getContent())
                .extracting(User::getUserCode)
                .containsExactlyInAnyOrder("USR0000002", "USR0000004");
    }

    @Test
    @DisplayName("El filtro por rol incluye cuentas habilitadas y deshabilitadas")
    void buscarPorRol_incluyeUsuariosHabilitadosYDeshabilitados() {
        guardarUsuariosParaFiltros();

        assertThat(userRepository.findByRole(ROLE_INSPECTOR, Pageable.unpaged()).getContent())
                .extracting(User::getUserCode)
                .containsExactlyInAnyOrder("USR0000001", "USR0000002");
    }

    @Test
    @DisplayName("La consulta paginada filtra por rol y habilitación")
    void buscarPaginaDeHabilitadosPorRol_devuelveSoloLosUsuariosQueCumplenAmbosFiltros() {
        guardarUsuariosParaFiltros();

        Page<User> pagina = userRepository.findByRoleAndEnabledTrue(ROLE_INSPECTOR, PageRequest.of(0, 1));

        assertThat(pagina.getTotalElements()).isEqualTo(1);
        assertThat(pagina.getContent()).extracting(User::getUserCode).containsExactly("USR0000001");
    }

    @Test
    @DisplayName("La lista por rol devuelve solo cuentas habilitadas")
    void listarHabilitadosPorRol_devuelveSoloLosUsuariosQueCumplenAmbosFiltros() {
        guardarUsuariosParaFiltros();

        assertThat(userRepository.findAllByRoleAndEnabledTrue(ROLE_INSPECTOR))
                .extracting(User::getUserCode)
                .containsExactly("USR0000001");
    }

    @Test
    @DisplayName("El recuento por rol incluye solo cuentas habilitadas")
    void contarHabilitadosPorRol_cuentaSoloLosUsuariosQueCumplenAmbosFiltros() {
        guardarUsuariosParaFiltros();

        assertThat(userRepository.countByRoleAndEnabledTrue(ROLE_INSPECTOR)).isEqualTo(1);
    }

    @Test
    @DisplayName("La comprobación de correo en uso excluye al usuario indicado")
    void comprobarCorreoEnUso_excluyeAlUsuarioIndicado() {
        User ane = guardarUsuario("USR0000001", "ane@example.com", ROLE_INSPECTOR, true);
        User leire = guardarUsuario("USR0000002", "leire@example.com", ROLE_INSPECTOR, true);

        assertThat(userRepository.existsByEmailAndIdNot(ane.getEmail(), ane.getId())).isFalse();
        assertThat(userRepository.existsByEmailAndIdNot(leire.getEmail(), ane.getId())).isTrue();
        assertThat(userRepository.existsByEmailAndIdNot("libre@example.com", ane.getId())).isFalse();
    }

    private void guardarUsuariosParaFiltros() {
        guardarUsuario("USR0000001", "inspector.habilitado@example.com", ROLE_INSPECTOR, true);
        guardarUsuario("USR0000002", "inspector.deshabilitado@example.com", ROLE_INSPECTOR, false);
        guardarUsuario("USR0000003", "tecnico.habilitado@example.com", ROLE_MAINTENANCE_TECHNICIAN, true);
        guardarUsuario("USR0000004", "tecnico.deshabilitado@example.com", ROLE_MAINTENANCE_TECHNICIAN, false);
    }

    private User guardarUsuario(String codigo, String correo, Role rol, boolean habilitado) {
        User user = new User(codigo, "Nombre", null, correo, "hash-de-prueba", rol);
        if (!habilitado) {
            user.disable();
        }
        return userRepository.saveAndFlush(user);
    }
}
