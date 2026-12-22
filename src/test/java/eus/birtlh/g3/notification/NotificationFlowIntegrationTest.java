package eus.birtlh.g3.notification;

import eus.birtlh.g3.incident.Incident;
import eus.birtlh.g3.incident.event.IncidentAssignedEvent;
import eus.birtlh.g3.incident.event.IncidentResolutionRejectedEvent;
import eus.birtlh.g3.incident.event.IncidentResponsibleInspectorReassignedEvent;
import eus.birtlh.g3.incident.repository.IncidentRepository;
import eus.birtlh.g3.notification.email.EmailNotification;
import eus.birtlh.g3.notification.email.EmailNotificationService;
import eus.birtlh.g3.notification.incident.IncidentAssignedNotificationListener;
import eus.birtlh.g3.notification.incident.IncidentResolutionRejectedNotificationListener;
import eus.birtlh.g3.notification.incident.IncidentResponsibleInspectorReassignedNotificationListener;
import eus.birtlh.g3.notification.preventive.PreventiveAssignedNotificationListener;
import eus.birtlh.g3.notification.telegram.TelegramNotificationService;
import eus.birtlh.g3.preventive.Preventive;
import eus.birtlh.g3.preventive.event.PreventiveAssignedEvent;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.util.Optional;
import java.util.stream.Stream;

import static eus.birtlh.g3.notification.NotificationFixtures.CODIGO_INCIDENCIA;
import static eus.birtlh.g3.notification.NotificationFixtures.CODIGO_PREVENTIVO;
import static eus.birtlh.g3.notification.NotificationFixtures.incidencia;
import static eus.birtlh.g3.notification.NotificationFixtures.preventivo;
import static eus.birtlh.g3.notification.NotificationFixtures.usuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(NotificationFlowIntegrationTest.Configuracion.class)
class NotificationFlowIntegrationTest {

    private static final long INCIDENCIA = 1L;
    private static final long PREVENTIVO = 2L;
    private static final long TECNICO = 3L;
    private static final long INSPECTOR = 4L;
    private static final long ADMINISTRADOR = 5L;
    private static final String CORREO_TECNICO = "iker@example.com";
    private static final String CORREO_INSPECTOR = "ane@example.com";

    @Autowired
    private ApplicationEventPublisher publicador;
    @Autowired
    private PlatformTransactionManager transactionManager;

    @MockitoBean
    private IncidentRepository incidentRepository;
    @MockitoBean
    private PreventiveRepository preventiveRepository;
    @MockitoBean
    private UserRepository userRepository;
    @MockitoBean
    private EmailNotificationService emailNotificationService;
    @MockitoBean
    private TelegramNotificationService telegramNotificationService;

    @BeforeEach
    void prepararDestinatariosYRegistros() {
        User administrador = usuario("Mikel", "Lasa", "mikel@example.com");
        User tecnico = usuario("Iker", "Rekalde", CORREO_TECNICO);
        User inspector = usuario("Ane", "García", CORREO_INSPECTOR);
        Incident incidenciaDisponible = incidencia();
        Preventive preventivoDisponible = preventivo(administrador);
        when(incidentRepository.findForAssignmentNotificationById(INCIDENCIA)).thenReturn(Optional.of(incidenciaDisponible));
        when(preventiveRepository.findForAssignmentNotificationById(PREVENTIVO)).thenReturn(Optional.of(preventivoDisponible));
        when(userRepository.findById(TECNICO)).thenReturn(Optional.of(tecnico));
        when(userRepository.findById(INSPECTOR)).thenReturn(Optional.of(inspector));
        when(userRepository.findById(ADMINISTRADOR)).thenReturn(Optional.of(administrador));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("eventos")
    @DisplayName("El correo y Telegram se envían después de confirmar cada evento transaccional")
    void publicarEventoTransaccional_enviaLosAvisosSoloTrasConfirmar(AvisoEsperado aviso) {
        new TransactionTemplate(transactionManager).executeWithoutResult(estado -> {
            publicador.publishEvent(aviso.evento());
            verifyNoInteractions(emailNotificationService, telegramNotificationService);
        });

        ArgumentCaptor<EmailNotification> correo = ArgumentCaptor.forClass(EmailNotification.class);
        ArgumentCaptor<String> mensaje = ArgumentCaptor.forClass(String.class);
        verify(emailNotificationService).sendEmail(correo.capture());
        verify(telegramNotificationService).sendMessage(mensaje.capture());
        assertThat(correo.getValue().recipient()).isEqualTo(aviso.destinatario());
        assertThat(correo.getValue().subject()).isEqualTo(aviso.asunto());
        assertThat(mensaje.getValue()).startsWith(aviso.asunto());
        verifyNoMoreInteractions(emailNotificationService, telegramNotificationService);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("eventos")
    @DisplayName("Revertir la transacción descarta los avisos pendientes de cada evento")
    void publicarEventoTransaccional_siSeRevierteLaTransaccionOmiteLosEnvios(AvisoEsperado aviso) {
        new TransactionTemplate(transactionManager).executeWithoutResult(estado -> {
            publicador.publishEvent(aviso.evento());
            verifyNoInteractions(emailNotificationService, telegramNotificationService);
            estado.setRollbackOnly();
        });

        verifyNoInteractions(emailNotificationService, telegramNotificationService);
    }

    private static Stream<Arguments> eventos() {
        return Stream.of(
                new AvisoEsperado("Incidencia " + CODIGO_INCIDENCIA + " asignada",
                        new IncidentAssignedEvent(INCIDENCIA, TECNICO, INSPECTOR, false), CORREO_TECNICO),
                new AvisoEsperado("Resolución rechazada · Incidencia " + CODIGO_INCIDENCIA,
                        new IncidentResolutionRejectedEvent(
                                CODIGO_INCIDENCIA, "REJ0000001", TECNICO, "La pérdida de presión continúa."
                        ),
                        CORREO_TECNICO),
                new AvisoEsperado("Cambio de inspector responsable de la incidencia " + CODIGO_INCIDENCIA,
                        new IncidentResponsibleInspectorReassignedEvent(INCIDENCIA, INSPECTOR, ADMINISTRADOR),
                        CORREO_INSPECTOR),
                new AvisoEsperado("Preventivo " + CODIGO_PREVENTIVO + " asignado",
                        new PreventiveAssignedEvent(PREVENTIVO, INSPECTOR, false), CORREO_INSPECTOR)
        ).map(aviso -> arguments(Named.of(aviso.asunto(), aviso)));
    }

    private record AvisoEsperado(String asunto, Object evento, String destinatario) {
    }

    @Configuration(proxyBeanMethods = false)
    @EnableTransactionManagement
    @Import({
            IncidentAssignedNotificationListener.class,
            IncidentResolutionRejectedNotificationListener.class,
            IncidentResponsibleInspectorReassignedNotificationListener.class,
            PreventiveAssignedNotificationListener.class
    })
    static class Configuracion {

        @Bean(destroyMethod = "shutdown")
        EmbeddedDatabase dataSource() {
            return new EmbeddedDatabaseBuilder()
                    .generateUniqueName(true)
                    .setType(EmbeddedDatabaseType.H2)
                    .build();
        }

        @Bean
        PlatformTransactionManager transactionManager(DataSource dataSource) {
            return new DataSourceTransactionManager(dataSource);
        }
    }
}
