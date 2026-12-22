package eus.birtlh.g3.machine;

import eus.birtlh.g3.machine.repository.MachineRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ActiveProfiles("test")
@DataJpaTest(showSql = false, properties = "spring.sql.init.mode=never")
class MachineRepositoryTest {

    private static final PageRequest PRIMERA_PAGINA = PageRequest.of(0, 1, Sort.by("id").descending());

    @Autowired
    private MachineRepository machineRepository;

    @Autowired
    private EntityManager entityManager;

    private Machine primeraMaquina;
    private Machine segundaMaquina;

    @BeforeEach
    void guardarMaquinas() {
        primeraMaquina = guardarMaquina("MAQ-BOMBA-01", "SN-BOMBA-01");
        segundaMaquina = guardarMaquina("MAQ-BOMBA-02", "SN-BOMBA-02");
        guardarMaquina("MAQ-MOTOR-01", "SN-MOTOR-01");
    }

    @Test
    @DisplayName("El alta asigna un ID y registra las fechas iniciales")
    void guardarMaquina_asignaIdYRegistraLasFechasIniciales() {
        Long id = primeraMaquina.getId();
        assertThat(id).isNotNull();
        entityManager.clear();

        Machine guardada = machineRepository.findById(id).orElseThrow();

        assertThat(guardada.getCreatedAt()).isNotNull();
        assertThat(guardada.getUpdatedAt()).isEqualTo(guardada.getCreatedAt());
    }

    @Test
    @DisplayName("La actualización persiste los cambios y conserva la fecha de creación")
    void actualizarMaquina_persisteLosCambiosYConservaLaFechaDeCreacion() {
        Long id = primeraMaquina.getId();

        // Fija la fecha anterior para comprobar el cambio sin depender de la precisión del reloj.
        Instant actualizacionAnterior = Instant.parse("2000-01-01T00:00:00Z");
        entityManager.createQuery("update Machine m set m.updatedAt = :instante where m.id = :id")
                .setParameter("instante", actualizacionAnterior)
                .setParameter("id", id)
                .executeUpdate();
        entityManager.clear();

        Machine antes = machineRepository.findById(id).orElseThrow();
        Instant fechaDeCreacion = antes.getCreatedAt();
        LocalDate fechaDePuestaEnServicio = antes.getCommissionedAt();
        antes.changeName("Bomba auxiliar");
        antes.changeStatus(MachineStatus.INACTIVE);
        machineRepository.flush();
        entityManager.clear();

        Machine actualizada = machineRepository.findById(id).orElseThrow();
        assertThat(actualizada.getName()).isEqualTo("Bomba auxiliar");
        assertThat(actualizada.getStatus()).isEqualTo(MachineStatus.INACTIVE);
        assertThat(actualizada.getCommissionedAt()).isEqualTo(fechaDePuestaEnServicio);
        assertThat(actualizada.getCreatedAt()).isEqualTo(fechaDeCreacion);
        assertThat(actualizada.getUpdatedAt()).isAfter(actualizacionAnterior);
    }

    @Test
    @DisplayName("La base de datos rechaza un código patrimonial duplicado")
    void guardarMaquina_rechazaUnCodigoPatrimonialDuplicado() {
        assertThatThrownBy(() -> guardarMaquina(primeraMaquina.getAssetCode(), "SN-LIBRE"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("La base de datos rechaza un número de serie duplicado")
    void guardarMaquina_rechazaUnNumeroDeSerieDuplicado() {
        assertThatThrownBy(() -> guardarMaquina("MAQ-LIBRE", primeraMaquina.getSerialNumber()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("La base de datos admite varias máquinas sin número de serie")
    void guardarMaquina_admiteVariasMaquinasSinNumeroDeSerie() {
        Long primera = guardarMaquina("MAQ-SIN-SERIE-01", null).getId();
        Long segunda = guardarMaquina("MAQ-SIN-SERIE-02", null).getId();
        entityManager.clear();

        assertThat(machineRepository.findAllById(List.of(primera, segunda)))
                .hasSize(2)
                .allSatisfy(maquina -> assertThat(maquina.getSerialNumber()).isNull());
    }

    @Test
    @DisplayName("El código patrimonial se busca por fragmento y pagina solo las coincidencias")
    void buscarPorCodigoPatrimonial_encuentraCoincidenciasParcialesSinDistinguirMayusculas() {
        Page<Machine> primera = machineRepository.findByAssetCodeContainingIgnoreCase("maq-bomba", PRIMERA_PAGINA);
        Page<Machine> segunda = machineRepository.findByAssetCodeContainingIgnoreCase("maq-bomba", PRIMERA_PAGINA.next());

        comprobarPaginas(primera, segunda);
    }

    @Test
    @DisplayName("El número de serie se busca por fragmento y pagina solo las coincidencias")
    void buscarPorNumeroDeSerie_encuentraCoincidenciasParcialesSinDistinguirMayusculas() {
        Page<Machine> primera = machineRepository.findBySerialNumberContainingIgnoreCase("sn-bomba", PRIMERA_PAGINA);
        Page<Machine> segunda = machineRepository.findBySerialNumberContainingIgnoreCase("sn-bomba", PRIMERA_PAGINA.next());

        comprobarPaginas(primera, segunda);
    }

    @Test
    @DisplayName("El filtro por estado devuelve y cuenta solo las máquinas del estado solicitado")
    void buscarPorEstado_devuelveSoloMaquinasDelEstadoSolicitado() {
        segundaMaquina.changeStatus(MachineStatus.INACTIVE);
        machineRepository.flush();
        entityManager.clear();

        Page<Machine> resultado = machineRepository.findByStatus(MachineStatus.INACTIVE, PRIMERA_PAGINA);

        assertThat(resultado.getContent()).extracting(Machine::getId).containsExactly(segundaMaquina.getId());
        assertThat(resultado.getTotalElements()).isEqualTo(1);
        assertThat(resultado.getTotalPages()).isEqualTo(1);
    }

    @Test
    @DisplayName("La comprobación del código patrimonial distingue valores libres, propios y ajenos")
    void comprobarCodigoPatrimonialEnUso_distingueCodigosLibresPropiosYAjenos() {
        Long id = primeraMaquina.getId();
        String propio = primeraMaquina.getAssetCode();
        String ajeno = segundaMaquina.getAssetCode();

        assertThat(machineRepository.existsByAssetCode(propio)).isTrue();
        assertThat(machineRepository.existsByAssetCode(ajeno)).isTrue();
        assertThat(machineRepository.existsByAssetCode("MAQ-LIBRE")).isFalse();
        assertThat(machineRepository.existsByAssetCodeAndIdNot(propio, id)).isFalse();
        assertThat(machineRepository.existsByAssetCodeAndIdNot(ajeno, id)).isTrue();
        assertThat(machineRepository.existsByAssetCodeAndIdNot("MAQ-LIBRE", id)).isFalse();
    }

    @Test
    @DisplayName("La comprobación del número de serie distingue valores libres, propios y ajenos")
    void comprobarNumeroDeSerieEnUso_distingueNumerosLibresPropiosYAjenos() {
        Long id = primeraMaquina.getId();
        String propio = primeraMaquina.getSerialNumber();
        String ajeno = segundaMaquina.getSerialNumber();

        assertThat(machineRepository.existsBySerialNumber(propio)).isTrue();
        assertThat(machineRepository.existsBySerialNumber(ajeno)).isTrue();
        assertThat(machineRepository.existsBySerialNumber("SN-LIBRE")).isFalse();
        assertThat(machineRepository.existsBySerialNumberAndIdNot(propio, id)).isFalse();
        assertThat(machineRepository.existsBySerialNumberAndIdNot(ajeno, id)).isTrue();
        assertThat(machineRepository.existsBySerialNumberAndIdNot("SN-LIBRE", id)).isFalse();
    }

    private void comprobarPaginas(Page<Machine> primera, Page<Machine> segunda) {
        assertThat(primera.getContent()).extracting(Machine::getId).containsExactly(segundaMaquina.getId());
        assertThat(segunda.getContent()).extracting(Machine::getId).containsExactly(primeraMaquina.getId());
        assertThat(primera.getTotalElements()).isEqualTo(2);
        assertThat(segunda.getTotalElements()).isEqualTo(2);
        assertThat(primera.getTotalPages()).isEqualTo(2);
        assertThat(segunda.getTotalPages()).isEqualTo(2);
    }

    private Machine guardarMaquina(String codigo, String numeroDeSerie) {
        return machineRepository.saveAndFlush(new Machine(
                codigo, "Equipo de prueba", null, null, numeroDeSerie, null, LocalDate.of(2020, 1, 1)
        ));
    }
}
