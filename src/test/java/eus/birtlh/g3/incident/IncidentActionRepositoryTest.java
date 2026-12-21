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
import org.junit.jupiter.params.provider.CsvSource;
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
import java.util.Locale;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ActiveProfiles("test")
@DataJpaTest(showSql = false, properties = "spring.sql.init.mode=never")
@Sql("/incidencias/datos-repositorios.sql")
class IncidentActionRepositoryTest {

    private static final PageRequest PRIMERA_PAGINA = PageRequest.of(0, 1, Sort.by("id").descending());
    private static final Instant RECHAZO = Instant.parse("2026-01-15T12:00:00Z");
    private static final String FRAGMENTO = "123";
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
    @DisplayName("El alta asigna la fecha de una actuación y conserva la fecha indicada para un rechazo")
    void guardarActuacion_registraLaFechaYConservaLaFechaExplicitaDeUnRechazo() {
        Incident incidencia = guardarIncidencia("INC0000001", ane);
        IncidentAction actuacion = incidentActionRepository.saveAndFlush(new IncidentAction(
                "ACT0000001", incidencia, "Se revisó la válvula.", iker
        ));
        IncidentAction rechazo = guardarRechazo("REJ0000001", incidencia, ane, RECHAZO);
        assertThat(actuacion.getId()).isNotNull();
        assertThat(rechazo.getId()).isNotNull();
        entityManager.clear();

        assertThat(incidentActionRepository.findById(actuacion.getId()).orElseThrow().getCreatedAt()).isNotNull();
        assertThat(incidentActionRepository.findById(rechazo.getId()).orElseThrow().getCreatedAt()).isEqualTo(RECHAZO);
    }

    @Test
    @DisplayName("La base de datos rechaza que dos incidencias compartan el código de una entrada")
    void guardarActuacion_rechazaUnCodigoFuncionalDuplicado() {
        Incident primera = guardarIncidencia("INC0000001", ane);
        Incident segunda = guardarIncidencia("INC0000002", leire);
        guardarTrabajo("ACT0000001", primera, iker, RECHAZO);

        assertThat(incidentActionRepository.existsByIncidentActionCode("ACT0000001")).isTrue();
        assertThat(incidentActionRepository.existsByIncidentActionCode("ACT0000002")).isFalse();
        assertThatThrownBy(() -> guardarTrabajo("ACT0000001", segunda, unai, RECHAZO))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("La consulta por ID e incidencia excluye las entradas de otras incidencias")
    void consultarPorIdEIncidencia_excluyeUnaActuacionDeOtraIncidencia() {
        Incident primera = guardarIncidencia("INC0000001", ane);
        Incident segunda = guardarIncidencia("INC0000002", leire);
        IncidentAction actuacion = guardarTrabajo("ACT0000001", primera, iker, RECHAZO);

        assertThat(incidentActionRepository.findByIdAndIncidentId(actuacion.getId(), primera.getId()))
                .hasValueSatisfying(entrada -> assertThat(entrada.getIncidentActionCode()).isEqualTo("ACT0000001"));
        assertThat(incidentActionRepository.findByIdAndIncidentId(actuacion.getId(), segunda.getId())).isEmpty();
    }

    @Test
    @DisplayName("El historial combina actuaciones y rechazos ordenados por su fecha de registro")
    void listarHistorial_devuelveActuacionesYRechazosEnOrdenCronologicoAscendente() {
        Incident incidencia = guardarIncidencia("INC0000001", ane);
        Incident otra = guardarIncidencia("INC0000002", leire);
        IncidentAction posterior = guardarTrabajo("ACT0000002", incidencia, iker, RECHAZO.plusSeconds(1));
        IncidentAction rechazo = guardarRechazo("REJ0000001", incidencia, ane, RECHAZO);
        IncidentAction anterior = guardarTrabajo("ACT0000001", incidencia, iker, RECHAZO.minusSeconds(1));
        guardarTrabajo("ACT0000003", otra, unai, RECHAZO);

        assertThat(incidentActionRepository.findByIncidentIdOrderByCreatedAtAsc(incidencia.getId()))
                .extracting(IncidentAction::getId)
                .containsExactly(anterior.getId(), rechazo.getId(), posterior.getId());
    }

    @Test
    @DisplayName("La comprobación distingue el tipo y solo considera fechas estrictamente posteriores")
    void comprobarActuacionPorTipoYFecha_distingueLaIncidenciaElTipoYElInstanteLimite() {
        Incident incidencia = guardarIncidencia("INC0000001", ane);
        Incident otra = guardarIncidencia("INC0000002", leire);
        guardarRechazo("REJ0000001", incidencia, ane, RECHAZO.plusSeconds(1));
        guardarTrabajo("ACT0000002", otra, unai, RECHAZO.plusSeconds(1));
        Long id = incidencia.getId();

        assertThat(incidentActionRepository.existsByIncidentIdAndType(id, IncidentActionType.RESOLUTION_REJECTED)).isTrue();
        assertThat(incidentActionRepository.existsByIncidentIdAndType(id, IncidentActionType.WORK_PERFORMED)).isFalse();

        guardarTrabajo("ACT0000001", incidencia, iker, RECHAZO);

        assertThat(incidentActionRepository.existsByIncidentIdAndType(id, IncidentActionType.WORK_PERFORMED)).isTrue();
        assertThat(incidentActionRepository.existsByIncidentIdAndTypeAndCreatedAtAfter(
                id, IncidentActionType.WORK_PERFORMED, RECHAZO
        )).isFalse();
        assertThat(incidentActionRepository.existsByIncidentIdAndTypeAndCreatedAtAfter(
                id, IncidentActionType.WORK_PERFORMED, RECHAZO.minusSeconds(1)
        )).isTrue();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"WORK_PERFORMED, ACT, RESOLUTION_REJECTED, REJ", "RESOLUTION_REJECTED, REJ, WORK_PERFORMED, ACT"})
    @DisplayName("La búsqueda encuentra códigos completos y parciales de actuaciones y rechazos")
    void buscarActuacionesPorCodigo_encuentraCodigosCompletosYParcialesDeAmbosTipos(
            IncidentActionType tipo, String prefijo, IncidentActionType otroTipo, String otroPrefijo
    ) {
        Incident incidencia = guardarIncidencia("INC0000001", ane);
        Incident otra = guardarIncidencia("INC0000002", leire);
        IncidentAction primera = guardarEntrada(tipo, prefijo + "1230001", incidencia);
        IncidentAction segunda = guardarEntrada(tipo, prefijo + "1230002", otra);
        guardarEntrada(tipo, prefijo + "9000001", incidencia);
        guardarEntrada(otroTipo, otroPrefijo + "1230003", otra);

        String fragmento = prefijo.toLowerCase(Locale.ROOT) + FRAGMENTO;
        comprobarPaginas(pagina -> incidentActionRepository.findByIncidentActionCodeContainingIgnoreCase(fragmento, pagina),
                segunda, primera);
        Page<IncidentAction> codigoCompleto = incidentActionRepository.findByIncidentActionCodeContainingIgnoreCase(
                fragmento + "0001", PRIMERA_PAGINA
        );
        assertThat(codigoCompleto.getContent()).extracting(IncidentAction::getId).containsExactly(primera.getId());
        assertThat(codigoCompleto.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("El inspector encuentra las entradas de incidencias que comunicó o gestiona, una vez cada una")
    void buscarActuacionesComoInspector_incluyeComunicadasYACargoSinDuplicarlas() {
        Incident soloComunicada = guardarIncidencia("INC0000001", ane);
        soloComunicada.reassignResponsibleInspector(leire);
        Incident soloGestionada = guardarIncidencia("INC0000002", leire);
        soloGestionada.reassignResponsibleInspector(ane);
        Incident comunicadaYGestionada = guardarIncidencia("INC0000003", ane);
        Incident ajena = guardarIncidencia("INC0000004", leire);
        IncidentAction primera = guardarTrabajo("ACT1230001", soloComunicada, iker, RECHAZO);
        IncidentAction segunda = guardarRechazo("REJ1230001", soloGestionada, ane, RECHAZO);
        IncidentAction tercera = guardarTrabajo("ACT1230002", comunicadaYGestionada, unai, RECHAZO);
        guardarRechazo("REJ1230002", ajena, leire, RECHAZO);
        guardarTrabajo("ACT9000001", comunicadaYGestionada, iker, RECHAZO);

        comprobarPaginas(pagina -> incidentActionRepository.findVisibleToInspectorByCode(ane.getId(), FRAGMENTO, pagina),
                tercera, segunda, primera);
    }

    @Test
    @DisplayName("El técnico vigente ve el historial de la incidencia reasignada y el anterior deja de verlo")
    void buscarActuacionesComoTecnico_usaLaAsignacionVigenteAntesDePaginar() {
        Incident reasignada = guardarIncidencia("INC0000001", ane);
        reasignada.assignTechnician(iker);
        IncidentAction primera = guardarTrabajo("ACT1230001", reasignada, iker, RECHAZO.minusSeconds(1));
        IncidentAction segunda = guardarRechazo("REJ1230001", reasignada, ane, RECHAZO);
        reasignada.reassignTechnician(unai);
        Incident asignadaAIker = guardarIncidencia("INC0000002", leire);
        asignadaAIker.assignTechnician(iker);
        IncidentAction ajenaParaUnai = guardarTrabajo("ACT1230002", asignadaAIker, iker, RECHAZO);
        Incident sinTecnico = guardarIncidencia("INC0000003", leire);
        guardarRechazo("REJ1230002", sinTecnico, leire, RECHAZO);
        guardarTrabajo("ACT9000001", reasignada, unai, RECHAZO.plusSeconds(1));

        comprobarPaginas(pagina -> incidentActionRepository
                        .findByIncidentAssignedTechnicianIdAndIncidentActionCodeContainingIgnoreCase(unai.getId(), FRAGMENTO, pagina),
                segunda, primera);
        comprobarPaginas(pagina -> incidentActionRepository
                        .findByIncidentAssignedTechnicianIdAndIncidentActionCodeContainingIgnoreCase(iker.getId(), FRAGMENTO, pagina),
                ajenaParaUnai);
    }

    private Incident guardarIncidencia(String codigo, User comunicador) {
        return incidentRepository.saveAndFlush(new Incident(
                codigo, preventivo, "La bomba pierde presión.", IncidentSeverity.HIGH, comunicador
        ));
    }

    private IncidentAction guardarEntrada(IncidentActionType tipo, String codigo, Incident incidencia) {
        if (tipo == IncidentActionType.RESOLUTION_REJECTED) {
            return guardarRechazo(codigo, incidencia, ane, RECHAZO);
        }
        return guardarTrabajo(codigo, incidencia, iker, RECHAZO);
    }

    private IncidentAction guardarTrabajo(String codigo, Incident incidencia, User tecnico, Instant fecha) {
        IncidentAction actuacion = new IncidentAction(codigo, incidencia, "Se revisó la válvula.", tecnico);
        ReflectionTestUtils.setField(actuacion, "createdAt", fecha);
        return incidentActionRepository.saveAndFlush(actuacion);
    }

    private IncidentAction guardarRechazo(String codigo, Incident incidencia, User inspector, Instant fecha) {
        return incidentActionRepository.saveAndFlush(IncidentAction.resolutionRejected(codigo, incidencia, MOTIVO, inspector, fecha));
    }

    private static void comprobarPaginas(Function<Pageable, Page<IncidentAction>> consulta, IncidentAction... esperadas) {
        PageRequest solicitud = PRIMERA_PAGINA;
        for (IncidentAction esperada : esperadas) {
            Page<IncidentAction> pagina = consulta.apply(solicitud);
            assertThat(pagina.getContent()).extracting(IncidentAction::getId).containsExactly(esperada.getId());
            assertThat(pagina.getTotalElements()).isEqualTo(esperadas.length);
            assertThat(pagina.getTotalPages()).isEqualTo(esperadas.length);
            solicitud = solicitud.next();
        }
    }
}
