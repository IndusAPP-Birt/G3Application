package eus.birtlh.g3.incident;

import eus.birtlh.g3.incident.repository.IncidentActionRepository;
import eus.birtlh.g3.incident.repository.IncidentRepository;
import eus.birtlh.g3.preventive.Preventive;
import eus.birtlh.g3.user.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Arrays;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ActiveProfiles("test")
@DataJpaTest(showSql = false, properties = "spring.sql.init.mode=never")
@Sql("/incidencias/datos-repositorios.sql")
class IncidentRepositoryTest {

    private static final PageRequest PRIMERA_PAGINA = PageRequest.of(0, 1, Sort.by("id").descending());
    private static final PageRequest LISTADO = PageRequest.of(0, 20, Sort.by("id").descending());
    private static final Instant RECHAZO = Instant.parse("2026-01-15T12:00:00Z");
    private static final String FRAGMENTO = "inc123";
    private static final String MOTIVO = "La pérdida de presión continúa.";

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private IncidentActionRepository incidentActionRepository;

    @Autowired
    private EntityManager entityManager;

    private Preventive preventivo;
    private User ane;
    private User leire;
    private User iker;
    private User unai;

    @BeforeEach
    void cargarDatosDeReferencia() {
        preventivo = entityManager.getReference(Preventive.class, 101L);
        ane = entityManager.getReference(User.class, 101L);
        leire = entityManager.getReference(User.class, 102L);
        iker = entityManager.getReference(User.class, 201L);
        unai = entityManager.getReference(User.class, 202L);
    }

    @Test
    @DisplayName("El alta asigna un ID, registra las fechas y conserva el preventivo y los inspectores")
    void guardarIncidencia_asignaIdRegistraLasFechasYConservaElPreventivoYLosInspectores() {
        Incident incidencia = guardarIncidencia("INC0000001", ane);
        assertThat(incidencia.getId()).isNotNull();
        entityManager.clear();

        Incident guardada = incidentRepository.findById(incidencia.getId()).orElseThrow();

        assertThat(guardada.getCreatedAt()).isNotNull();
        assertThat(guardada.getUpdatedAt()).isEqualTo(guardada.getCreatedAt());
        assertThat(guardada.getPreventive().getId()).isEqualTo(preventivo.getId());
        assertThat(guardada.getReportedByInspector().getId()).isEqualTo(ane.getId());
        assertThat(guardada.getResponsibleInspector().getId()).isEqualTo(ane.getId());
    }

    @Test
    @DisplayName("La actualización persiste la asignación y conserva el código y la fecha de creación")
    void actualizarIncidencia_persisteElCambioYConservaElCodigoYLaFechaDeCreacion() {
        Incident incidencia = guardarIncidencia("INC0000001", ane);
        Long id = incidencia.getId();

        // Fija la fecha anterior para comprobar el cambio sin depender de la precisión del reloj.
        Instant actualizacionAnterior = Instant.parse("2000-01-01T00:00:00Z");
        entityManager.createQuery("update Incident i set i.updatedAt = :instante where i.id = :id")
                .setParameter("instante", actualizacionAnterior)
                .setParameter("id", id)
                .executeUpdate();
        entityManager.clear();

        Incident anterior = incidentRepository.findById(id).orElseThrow();
        Instant creacion = anterior.getCreatedAt();
        anterior.assignTechnician(entityManager.getReference(User.class, iker.getId()));
        incidentRepository.flush();
        entityManager.clear();

        Incident actualizada = incidentRepository.findById(id).orElseThrow();
        assertThat(actualizada.getAssignedTechnician().getId()).isEqualTo(iker.getId());
        assertThat(actualizada.getAssignedAt()).isNotNull();
        assertThat(actualizada.getStatus()).isEqualTo(IncidentStatus.ASSIGNED);
        assertThat(actualizada.getIncidentCode()).isEqualTo("INC0000001");
        assertThat(actualizada.getCreatedAt()).isEqualTo(creacion);
        assertThat(actualizada.getUpdatedAt()).isAfter(actualizacionAnterior);
    }

    @Test
    @DisplayName("La base de datos rechaza un código funcional duplicado")
    void guardarIncidencia_rechazaUnCodigoFuncionalDuplicado() {
        Incident incidencia = guardarIncidencia("INC0000001", ane);

        assertThat(incidentRepository.existsByIncidentCode(incidencia.getIncidentCode())).isTrue();
        assertThat(incidentRepository.existsByIncidentCode("INC0000002")).isFalse();
        assertThatThrownBy(() -> guardarIncidencia(incidencia.getIncidentCode(), leire))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("La búsqueda parcial por código pagina las coincidencias por ID descendente")
    void buscarPorCodigo_encuentraCoincidenciasParcialesSinDistinguirMayusculasYConTotales() {
        Incident primera = guardarIncidencia("INC1230001", ane);
        Incident segunda = guardarIncidencia("INC1230002", leire);
        guardarIncidencia("INC9000001", ane);

        comprobarPaginas(pagina -> incidentRepository.findByIncidentCodeContainingIgnoreCase(FRAGMENTO, pagina),
                segunda, primera);
    }

    @Test
    @DisplayName("El listado por preventivo incluye solo las incidencias vinculadas")
    void listarPorPreventivo_devuelveSoloLasIncidenciasVinculadas() {
        Incident primera = guardarIncidencia("INC0000001", ane);
        Incident segunda = guardarIncidencia("INC0000002", leire);
        incidentRepository.saveAndFlush(new Incident("INC0000003",
                entityManager.getReference(Preventive.class, 102L), "Fuga de aceite.", IncidentSeverity.MEDIUM, ane));

        comprobarPaginas(pagina -> incidentRepository.findAllByPreventiveId(preventivo.getId(), pagina), segunda, primera);
    }

    @Test
    @DisplayName("Los filtros administrativos por técnico y comunicador se aplican al usuario indicado")
    void listarPorTecnicoOComunicador_devuelveSoloLasIncidenciasDeLaPersonaIndicada() {
        Incident comunicadaPorAne = guardarIncidencia("INC0000001", ane);
        comunicadaPorAne.assignTechnician(unai);
        comunicadaPorAne.reassignResponsibleInspector(leire);
        Incident asignadaAIker = guardarIncidencia("INC0000002", leire);
        asignadaAIker.assignTechnician(iker);
        asignadaAIker.reassignResponsibleInspector(ane);
        guardarIncidencia("INC0000003", leire);

        comprobarListado(incidentRepository.findByAssignedTechnicianId(iker.getId(), LISTADO), asignadaAIker);
        comprobarListado(incidentRepository.findByReportedByInspectorId(ane.getId(), LISTADO), comunicadaPorAne);
    }

    @Test
    @DisplayName("Los filtros administrativos por estado y gravedad aplican el criterio indicado")
    void filtrarPorEstadoOGravedad_devuelveSoloLasIncidenciasQueCumplenElCriterio() {
        Incident altaAbierta = guardarIncidencia("INC0000001", ane);
        Incident altaAsignada = guardarIncidencia("INC0000002", leire);
        altaAsignada.assignTechnician(iker);
        Incident mediaAbierta = incidentRepository.saveAndFlush(new Incident(
                "INC0000003", preventivo, "Fuga de aceite.", IncidentSeverity.MEDIUM, leire
        ));

        comprobarListado(incidentRepository.findByStatus(IncidentStatus.OPEN, LISTADO), mediaAbierta, altaAbierta);
        comprobarListado(incidentRepository.findBySeverity(IncidentSeverity.HIGH, LISTADO), altaAsignada, altaAbierta);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(FiltroPersonal.class)
    @DisplayName("Las consultas del técnico aplican la asignación vigente y el filtro antes de paginar")
    void consultarAsignadasAlTecnico_aplicaElFiltroAntesDePaginar(FiltroPersonal filtro) {
        IncidenciasPersonales datos = guardarIncidenciasPersonales();
        String correo = iker.getEmail();

        comprobarConsultaPersonal(filtro, datos, datos.recibida(),
                pagina -> incidentRepository.findByAssignedTechnicianEmail(correo, pagina),
                pagina -> incidentRepository.findByAssignedTechnicianEmailAndIncidentCodeContainingIgnoreCase(correo, FRAGMENTO, pagina),
                pagina -> incidentRepository.findByAssignedTechnicianEmailAndStatus(correo, IncidentStatus.IN_PROGRESS, pagina),
                pagina -> incidentRepository.findByAssignedTechnicianEmailAndSeverity(correo, IncidentSeverity.HIGH, pagina));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(FiltroPersonal.class)
    @DisplayName("Las consultas del comunicador incluyen las incidencias transferidas y aplican el filtro indicado")
    void consultarComunicadasPorElInspector_incluyeLasTransferidasYAplicaElFiltroElegido(FiltroPersonal filtro) {
        IncidenciasPersonales datos = guardarIncidenciasPersonales();
        String correo = ane.getEmail();

        comprobarConsultaPersonal(filtro, datos, datos.transferida(),
                pagina -> incidentRepository.findByReportedByInspectorEmail(correo, pagina),
                pagina -> incidentRepository.findByReportedByInspectorEmailAndIncidentCodeContainingIgnoreCase(correo, FRAGMENTO, pagina),
                pagina -> incidentRepository.findByReportedByInspectorEmailAndStatus(correo, IncidentStatus.IN_PROGRESS, pagina),
                pagina -> incidentRepository.findByReportedByInspectorEmailAndSeverity(correo, IncidentSeverity.HIGH, pagina));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(FiltroPersonal.class)
    @DisplayName("Las consultas de gestión usan el responsable vigente y aplican el filtro indicado")
    void consultarACargoDelInspector_usaElResponsableVigenteYAplicaElFiltroElegido(FiltroPersonal filtro) {
        IncidenciasPersonales datos = guardarIncidenciasPersonales();
        String correo = ane.getEmail();

        comprobarConsultaPersonal(filtro, datos, datos.recibida(),
                pagina -> incidentRepository.findByResponsibleInspectorEmail(correo, pagina),
                pagina -> incidentRepository.findByResponsibleInspectorEmailAndIncidentCodeContainingIgnoreCase(correo, FRAGMENTO, pagina),
                pagina -> incidentRepository.findByResponsibleInspectorEmailAndStatus(correo, IncidentStatus.IN_PROGRESS, pagina),
                pagina -> incidentRepository.findByResponsibleInspectorEmailAndSeverity(correo, IncidentSeverity.HIGH, pagina));
    }

    @Test
    @DisplayName("El recuento tras un rechazo exige trabajo posterior y usa el técnico y el estado")
    void contarIncidenciasPendientesDeActuacionTrasRechazo_usaElTecnicoElEstadoYLaFechaDelRechazo() {
        Incident conTrabajoAnterior = guardarIncidenciaRechazada("INC0000001", iker);
        Incident conTrabajoSimultaneo = guardarIncidenciaRechazada("INC0000002", iker);
        Incident conTrabajoPosterior = guardarIncidenciaRechazada("INC0000003", iker);
        guardarIncidenciaRechazada("INC0000004", unai);
        ponerEnProgreso(guardarIncidencia("INC0000005", ane), iker);
        guardarTrabajoEn("ACT0000001", conTrabajoAnterior, RECHAZO.minusSeconds(1));
        guardarTrabajoEn("ACT0000002", conTrabajoSimultaneo, RECHAZO);
        guardarTrabajoEn("ACT0000003", conTrabajoPosterior, RECHAZO.plusSeconds(1));
        incidentActionRepository.saveAndFlush(IncidentAction.resolutionRejected(
                "REJ0000001", conTrabajoAnterior, MOTIVO, ane, RECHAZO.plusSeconds(2)
        ));

        assertThat(incidentRepository.countIncidentsAwaitingActionAfterRejection(iker.getEmail(), IncidentStatus.IN_PROGRESS))
                .isEqualTo(2);
        assertThat(incidentRepository.countIncidentsAwaitingActionAfterRejection(unai.getEmail(), IncidentStatus.IN_PROGRESS))
                .isEqualTo(1);
        assertThat(incidentRepository.countIncidentsAwaitingActionAfterRejection(iker.getEmail(), IncidentStatus.RESOLVED))
                .isZero();
    }

    private Incident guardarIncidencia(String codigo, User comunicador) {
        return incidentRepository.saveAndFlush(new Incident(
                codigo, preventivo, "La bomba pierde presión.", IncidentSeverity.HIGH, comunicador
        ));
    }

    private IncidenciasPersonales guardarIncidenciasPersonales() {
        Incident propia = incidentRepository.saveAndFlush(new Incident(
                "INC1230001", preventivo, "La bomba pierde presión.", IncidentSeverity.MEDIUM, ane
        ));
        ponerEnProgreso(propia, iker);
        Incident transferida = guardarIncidencia("INC1230002", ane);
        transferida.reassignResponsibleInspector(leire);
        ponerEnProgreso(transferida, unai);
        Incident recibida = guardarIncidencia("INC1230003", leire);
        recibida.reassignResponsibleInspector(ane);
        ponerEnProgreso(recibida, iker);
        Incident soloCodigo = guardarIncidencia("INC1230004", ane);
        soloCodigo.assignTechnician(iker);
        Incident soloEstado = guardarIncidencia("INC9000001", ane);
        ponerEnProgreso(soloEstado, iker);
        ponerEnProgreso(guardarIncidencia("INC1230005", leire), unai);
        incidentRepository.flush();
        return new IncidenciasPersonales(propia, transferida, recibida, soloCodigo, soloEstado);
    }

    private Incident guardarIncidenciaRechazada(String codigo, User tecnico) {
        Incident incidencia = guardarIncidencia(codigo, ane);
        ponerEnProgreso(incidencia, tecnico);
        incidencia.resolve();
        incidencia.rejectResolution(MOTIVO);
        ReflectionTestUtils.setField(incidencia, "resolutionRejectedAt", RECHAZO);
        incidentRepository.flush();
        return incidencia;
    }

    private void guardarTrabajoEn(String codigo, Incident incidencia, Instant instante) {
        IncidentAction actuacion = new IncidentAction(codigo, incidencia, "Se revisó la válvula.", iker);
        ReflectionTestUtils.setField(actuacion, "createdAt", instante);
        incidentActionRepository.saveAndFlush(actuacion);
    }

    private static void ponerEnProgreso(Incident incidencia, User tecnico) {
        incidencia.assignTechnician(tecnico);
        incidencia.start();
    }

    private static void comprobarConsultaPersonal(
            FiltroPersonal filtro, IncidenciasPersonales datos, Incident relacionada,
            Function<Pageable, Page<Incident>> listado, Function<Pageable, Page<Incident>> porCodigo,
            Function<Pageable, Page<Incident>> porEstado, Function<Pageable, Page<Incident>> porGravedad
    ) {
        if (filtro == FiltroPersonal.CODIGO) {
            comprobarPaginas(porCodigo, datos.soloCodigo(), relacionada, datos.propia());
        } else if (filtro == FiltroPersonal.ESTADO) {
            comprobarPaginas(porEstado, datos.soloEstado(), relacionada, datos.propia());
        } else if (filtro == FiltroPersonal.GRAVEDAD) {
            comprobarPaginas(porGravedad, datos.soloEstado(), datos.soloCodigo(), relacionada);
        } else {
            comprobarPaginas(listado, datos.soloEstado(), datos.soloCodigo(), relacionada, datos.propia());
        }
    }

    private static void comprobarPaginas(Function<Pageable, Page<Incident>> consulta, Incident... esperadas) {
        PageRequest solicitud = PRIMERA_PAGINA;
        for (Incident esperada : esperadas) {
            Page<Incident> pagina = consulta.apply(solicitud);
            assertThat(pagina.getContent()).extracting(Incident::getId).containsExactly(esperada.getId());
            assertThat(pagina.getTotalElements()).isEqualTo(esperadas.length);
            assertThat(pagina.getTotalPages()).isEqualTo(esperadas.length);
            solicitud = solicitud.next();
        }
    }

    private static void comprobarListado(Page<Incident> resultado, Incident... esperadas) {
        assertThat(resultado.getContent()).extracting(Incident::getId)
                .containsExactlyElementsOf(Arrays.stream(esperadas).map(Incident::getId).toList());
        assertThat(resultado.getTotalElements()).isEqualTo(esperadas.length);
    }

    private enum FiltroPersonal {
        SIN_FILTRO,
        CODIGO,
        ESTADO,
        GRAVEDAD
    }

    private record IncidenciasPersonales(
            Incident propia, Incident transferida, Incident recibida, Incident soloCodigo, Incident soloEstado
    ) {
    }
}
