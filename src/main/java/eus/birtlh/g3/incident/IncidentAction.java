package eus.birtlh.g3.incident;

import eus.birtlh.g3.user.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Registro inmutable de una actuación de mantenimiento, identificado por un código funcional único.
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
                        name = "incident_actions_code_key", columnList = "incident_action_code", unique = true
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IncidentAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "incident_action_code", nullable = false, updatable = false, length = 10)
    private String incidentActionCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false, updatable = false)
    private Incident incident;

    @Column(nullable = false, length = 2_000)
    private String workPerformed;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "performed_by_technician_id", nullable = false, updatable = false)
    private User performedByTechnician;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Crea una actuación asociada a una incidencia.
     *
     * @param incidentActionCode    código funcional generado para la actuación
     * @param incident              incidencia sobre la que se realiza la actuación
     * @param workPerformed         trabajo realizado por el técnico
     * @param performedByTechnician técnico que registra la actuación
     */
    IncidentAction(
            String incidentActionCode,
            Incident incident,
            String workPerformed,
            User performedByTechnician
    ) {
        this.incidentActionCode = incidentActionCode;
        this.incident = incident;
        this.workPerformed = workPerformed;
        this.performedByTechnician = performedByTechnician;
    }

    /**
     * Registra el instante de creación al guardar la actuación por primera vez.
     */
    @PrePersist
    private void onPersist() {
        createdAt = Instant.now();
    }
}
