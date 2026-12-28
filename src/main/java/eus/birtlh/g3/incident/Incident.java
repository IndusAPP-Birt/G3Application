package eus.birtlh.g3.incident;

import eus.birtlh.g3.preventive.Preventive;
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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;

import java.time.Instant;

/**
 * Incidencia comunicada durante un preventivo, identificada por un código funcional inmutable.
 */
@Entity
@Table(
        name = "incidents",
        indexes = {
                @Index(
                        name = "incidents_incident_code_key",
                        columnList = "incident_code",
                        unique = true
                ),
                @Index(
                        name = "incidents_preventive_key",
                        columnList = "preventive_id"
                ),
                @Index(
                        name = "incidents_technician_status_key",
                        columnList = "assigned_technician_id, status"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Incident {

    // TODO: Valorar añadir @Version para detectar actualizaciones concurrentes. Aunque sea poco
    //  probable, un cierre y un rechazo simultáneos pueden partir de RESOLVED y sobrescribirse.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "incident_code",
            nullable = false,
            updatable = false,
            length = 10
    )
    private String incidentCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "preventive_id", nullable = false, updatable = false)
    private Preventive preventive;

    @Column(nullable = false, length = 2_000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IncidentSeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IncidentStatus status = IncidentStatus.OPEN;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reported_by_inspector_id", nullable = false, updatable = false)
    private User reportedByInspector;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "responsible_inspector_id", nullable = false)
    private User responsibleInspector;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_technician_id")
    private User assignedTechnician;

    @Column(name = "assigned_at")
    private Instant assignedAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "resolution_rejected_reason", length = 500)
    private String resolutionRejectedReason;

    @Column(name = "resolution_rejected_at")
    private Instant resolutionRejectedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Crea una incidencia en estado {@link IncidentStatus#OPEN} y asigna la gestión al inspector que la comunica.
     *
     * @param incidentCode        código funcional único e inmutable de la incidencia
     * @param preventive          preventivo en el que se detecta la incidencia
     * @param description         descripción del problema detectado
     * @param severity            gravedad asignada a la incidencia
     * @param reportedByInspector inspector que comunica la incidencia
     */
    @Contract(pure = true)
    Incident(
            String incidentCode,
            Preventive preventive,
            String description,
            IncidentSeverity severity,
            User reportedByInspector
    ) {
        this.incidentCode = incidentCode;
        this.preventive = preventive;
        this.description = description;
        this.severity = severity;
        this.reportedByInspector = reportedByInspector;
        this.responsibleInspector = reportedByInspector;
    }

    /**
     * Asigna el técnico, registra el instante de asignación y cambia el estado a {@link IncidentStatus#ASSIGNED}.
     *
     * @param technician técnico de mantenimiento que recibe la incidencia
     */
    void assignTechnician(User technician) {
        assignedTechnician = technician;
        assignedAt = Instant.now();
        status = IncidentStatus.ASSIGNED;
    }

    /**
     * Cambia el técnico responsable de una incidencia asignada o en curso y registra
     * el momento de la reasignación. Conserva el estado, el inicio de la reparación y sus actuaciones.
     *
     * @param technician nuevo técnico de mantenimiento validado por el servicio
     */
    void reassignTechnician(User technician) {
        assignedTechnician = technician;
        assignedAt = Instant.now();
    }

    /**
     * Transfiere la gestión de la incidencia a otro inspector y conserva el inspector que la comunicó.
     *
     * @param responsibleInspector inspector que asumirá la gestión
     */
    void reassignResponsibleInspector(User responsibleInspector) {
        this.responsibleInspector = responsibleInspector;
    }

    /**
     * Registra el instante de inicio de la reparación y cambia el estado a {@link IncidentStatus#IN_PROGRESS}.
     */
    void start() {
        startedAt = Instant.now();
        status = IncidentStatus.IN_PROGRESS;
    }

    /**
     * Registra el instante de resolución, cambia el estado a {@link IncidentStatus#RESOLVED}
     * y limpia el motivo y la fecha de cualquier rechazo vigente.
     * La entrada {@code REJ} se conserva en el historial.
     */
    void resolve() {
        resolvedAt = Instant.now();
        resolutionRejectedReason = null;
        resolutionRejectedAt = null;
        status = IncidentStatus.RESOLVED;
    }

    /**
     * Devuelve la incidencia a {@link IncidentStatus#IN_PROGRESS} y limpia la fecha de resolución.
     * Registra el rechazo vigente y conserva el técnico asignado, la fecha de inicio y las actuaciones.
     *
     * @param reason motivo del rechazo
     */
    void rejectResolution(String reason) {
        resolutionRejectedReason = reason;
        resolutionRejectedAt = Instant.now();
        resolvedAt = null;
        status = IncidentStatus.IN_PROGRESS;
    }

    /**
     * Registra el instante de cierre y cambia el estado a {@link IncidentStatus#CLOSED}.
     */
    void close() {
        closedAt = Instant.now();
        status = IncidentStatus.CLOSED;
    }

    /**
     * Establece el mismo instante de creación y de última actualización al guardar la incidencia por primera vez.
     */
    @PrePersist
    private void onPersist() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    /**
     * Registra el instante de la última actualización de la incidencia.
     */
    @PreUpdate
    private void onUpdate() {
        updatedAt = Instant.now();
    }
}
