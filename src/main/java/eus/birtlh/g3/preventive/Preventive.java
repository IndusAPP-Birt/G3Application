package eus.birtlh.g3.preventive;

import eus.birtlh.g3.preventive.exception.execution.PreventiveWorkReportRequiredException;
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
import org.jspecify.annotations.NonNull;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Representa un mantenimiento preventivo programado y conserva los datos del plan al generarlo.
 */
@Entity
@Table(
        name = "preventives",
        indexes = {
                @Index(
                        name = "preventives_assignment_due_date_key",
                        columnList = "preventive_plan_assignment_id, due_date",
                        unique = true
                ),
                @Index(
                        name = "preventives_assigned_by_administrator_key",
                        columnList = "assigned_by_administrator_id"
                ),
                @Index(
                        name = "preventive_code_key",
                        columnList = "preventive_code",
                        unique = true
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Preventive {

    // TODO: Valorar añadir @Version para detectar actualizaciones concurrentes del mismo preventivo.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "preventive_code",
            nullable = false,
            updatable = false,
            length = 10
    )
    private String preventiveCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "preventive_plan_assignment_id", nullable = false, updatable = false)
    private PreventivePlanAssignment preventivePlanAssignment;

    @Column(
            name = "plan_name",
            nullable = false,
            length = PreventiveValidationConstraints.MAX_NAME_LENGTH,
            updatable = false
    )
    private String planName;

    @Column(
            name = "plan_description",
            length = PreventiveValidationConstraints.MAX_DESCRIPTION_LENGTH,
            updatable = false
    )
    private String planDescription;

    @Column(name = "due_date", nullable = false, updatable = false)
    private LocalDate dueDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by_administrator_id")
    private User assignedByAdministrator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_inspector_id")
    private User assignedInspector;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PreventiveStatus status = PreventiveStatus.PENDING;

    @Column(name = "work_performed", length = PreventiveValidationConstraints.MAX_WORK_PERFORMED_LENGTH)
    private String workPerformed;

    @Column(name = "assigned_at")
    private Instant assignedAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Crea un preventivo pendiente desde una asignación y una fecha prevista de ejecución.
     *
     * <p>Conserva una copia del nombre y la descripción de la plantilla para preservar el
     * contexto histórico de la ejecución.</p>
     *
     * @param preventiveCode           código funcional generado para esta ejecución
     * @param preventivePlanAssignment asignación de plantilla y máquina que origina el preventivo
     * @param dueDate                  fecha prevista inmutable para realizar el preventivo
     */
    Preventive(
            String preventiveCode,
            @NonNull PreventivePlanAssignment preventivePlanAssignment,
            LocalDate dueDate
    ) {
        this.preventiveCode = preventiveCode;
        this.preventivePlanAssignment = preventivePlanAssignment;
        this.planName = preventivePlanAssignment.getPreventivePlan().getName();
        this.planDescription = preventivePlanAssignment.getPreventivePlan().getDescription();
        this.dueDate = dueDate;
    }

    /**
     * Pasa el preventivo pendiente a asignado y registra el inspector, el administrador y la fecha.
     *
     * @param inspector     inspector habilitado seleccionado para la asignación
     * @param administrator administrador autenticado que realiza la asignación
     */
    void assignInspector(User inspector, User administrator) {
        assignedInspector = inspector;
        assignedByAdministrator = administrator;
        assignedAt = Instant.now();
        status = PreventiveStatus.ASSIGNED;
    }

    /**
     * Cambia el inspector responsable de un preventivo asignado o en progreso y registra
     * el administrador y la fecha de la nueva asignación. Conserva el estado y el trabajo previo.
     *
     * @param inspector     nuevo inspector validado por el servicio
     * @param administrator administrador autenticado que realiza la reasignación
     */
    void reassignInspector(User inspector, User administrator) {
        assignedInspector = inspector;
        assignedByAdministrator = administrator;
        assignedAt = Instant.now();
    }

    /**
     * Registra el inicio de la ejecución del preventivo.
     */
    void start() {
        startedAt = Instant.now();
        status = PreventiveStatus.IN_PROGRESS;
    }

    /**
     * Registra o corrige el trabajo realizado durante la ejecución del preventivo.
     *
     * @param workPerformed descripción del trabajo realizado
     */
    void recordWorkPerformed(String workPerformed) {
        this.workPerformed = workPerformed;
    }

    /**
     * Marca el preventivo como completado y registra la fecha de finalización.
     *
     * @throws PreventiveWorkReportRequiredException si el trabajo realizado es nulo o está en blanco
     */
    void complete() {
        if (workPerformed == null || workPerformed.isBlank()) {
            throw new PreventiveWorkReportRequiredException(
                    "Debe registrar el trabajo realizado antes de completar el preventivo."
            );
        }

        completedAt = Instant.now();
        status = PreventiveStatus.COMPLETED;
    }

    /**
     * Establece las fechas de creación y de última actualización antes de persistir el
     * preventivo.
     */
    @PrePersist
    private void onPersist() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    /**
     * Actualiza la fecha de última modificación antes de actualizar el preventivo persistido.
     */
    @PreUpdate
    private void onUpdate() {
        updatedAt = Instant.now();
    }
}
