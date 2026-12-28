package eus.birtlh.g3.incident;

import eus.birtlh.g3.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

import java.time.Instant;

/**
 * Registro del trabajo de un técnico o del rechazo de una resolución, con un código funcional único.
 */
@Entity
@Table(
        name = "incident_actions",
        indexes = {
                @Index(
                        name = "incident_actions_incident_created_key",
                        columnList = "incident_id, created_at"
                ),
                @Index(
                        name = "incident_actions_code_key",
                        columnList = "incident_action_code",
                        unique = true
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IncidentAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "incident_action_code",
            nullable = false,
            updatable = false,
            length = 10
    )
    private String incidentActionCode;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "action_type",
            nullable = false,
            updatable = false
    )
    private IncidentActionType type = IncidentActionType.WORK_PERFORMED;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false, updatable = false)
    private Incident incident;

    // TODO: Valorar renombrar workPerformed a description, ya que también guarda el motivo del rechazo.
    //  Conservar el nombre de la columna y el campo workPerformed en la respuesta de la API.
    @Column(nullable = false, length = 2_000)
    private String workPerformed;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recorded_by_id", nullable = false, updatable = false)
    private User recordedBy;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    /**
     * Crea una actuación de mantenimiento asociada a una incidencia.
     *
     * @param incidentActionCode    código funcional generado para la actuación
     * @param incident              incidencia sobre la que se realiza la actuación
     * @param workPerformed         trabajo realizado por el técnico
     * @param recordedBy            técnico que registra la actuación
     */
    @Contract(pure = true)
    IncidentAction(
            String incidentActionCode,
            Incident incident,
            String workPerformed,
            User recordedBy
    ) {
        this.incidentActionCode = incidentActionCode;
        this.incident = incident;
        this.workPerformed = workPerformed;
        this.recordedBy = recordedBy;
    }

    /**
     * Crea la entrada de historial de una resolución rechazada.
     *
     * @param incidentActionCode código funcional con prefijo REJ
     * @param incident           incidencia cuya resolución se rechaza
     * @param reason             motivo del rechazo
     * @param inspector          inspector responsable que rechaza la resolución
     * @param rejectedAt         instante en que se rechazó la resolución
     * @return entrada de historial con el motivo, el autor y el instante del rechazo
     */
    static @NonNull IncidentAction resolutionRejected(
            String incidentActionCode,
            Incident incident,
            String reason,
            User inspector,
            Instant rejectedAt
    ) {
        IncidentAction action = new IncidentAction(
                incidentActionCode,
                incident,
                reason,
                inspector
        );
        action.type = IncidentActionType.RESOLUTION_REJECTED;
        action.createdAt = rejectedAt;
        return action;
    }

    /**
     * Asigna el instante de creación al guardar una entrada {@code ACT} y conserva
     * la fecha del rechazo ya registrada en una entrada {@code REJ}.
     */
    @PrePersist
    private void onPersist() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
