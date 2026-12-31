package eus.birtlh.g3.preventive;

import eus.birtlh.g3.machine.Machine;
import eus.birtlh.g3.machine.MachineStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Vincula un plan preventivo a una máquina y configura el calendario de sus preventivos.
 */
@Entity
@Table(
        name = "preventive_plan_assignments",
        indexes = {
                @Index(
                        name = "preventive_plan_assignments_code_key",
                        columnList = "preventive_plan_assignment_code",
                        unique = true
                )
        },
        uniqueConstraints = @UniqueConstraint(
                name = "preventive_plan_assignments_plan_machine_key",
                columnNames = {"preventive_plan_id", "machine_id"}
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PreventivePlanAssignment {

    // TODO: Valorar control de concurrencia para evitar que una actualización del calendario
    //  sobrescriba cambios realizados durante la generación de preventivos.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "preventive_plan_assignment_code",
            nullable = false,
            updatable = false,
            length = 10
    )
    private String preventivePlanAssignmentCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "preventive_plan_id", nullable = false, updatable = false)
    private PreventivePlan preventivePlan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "machine_id", nullable = false, updatable = false)
    private Machine machine;

    @Column(name = "interval_days", nullable = false)
    private int intervalDays;

    @Column(name = "notice_days", nullable = false)
    private int noticeDays;

    @Column(name = "next_due_date", nullable = false)
    private LocalDate nextDueDate;

    @Column(nullable = false)
    private boolean active = true;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Crea una asignación activa con el código generado por el servicio, la plantilla y la
     * máquina seleccionadas y el calendario indicado en el DTO de alta.
     *
     * @param preventivePlanAssignmentCode código funcional generado para la asignación
     * @param preventivePlan               plantilla preventiva que se asigna
     * @param machine                      máquina a la que se aplica la plantilla
     * @param intervalDays                 número de días entre mantenimientos preventivos consecutivos
     * @param noticeDays                   días de antelación para generar el mantenimiento preventivo
     * @param nextDueDate                  próximo vencimiento previsto
     */
    @Contract(pure = true)
    PreventivePlanAssignment(
            String preventivePlanAssignmentCode,
            PreventivePlan preventivePlan,
            Machine machine,
            int intervalDays,
            int noticeDays,
            LocalDate nextDueDate
    ) {
        this.preventivePlanAssignmentCode = preventivePlanAssignmentCode;
        this.preventivePlan = preventivePlan;
        this.machine = machine;
        this.intervalDays = intervalDays;
        this.noticeDays = noticeDays;
        this.nextDueDate = nextDueDate;
    }

    /**
     * Cambia la frecuencia de la planificación.
     *
     * @param intervalDays número de días ya validado entre mantenimientos consecutivos
     */
    void changeIntervalDays(int intervalDays) {
        this.intervalDays = intervalDays;
    }

    /**
     * Cambia el margen de aviso de la planificación.
     *
     * @param noticeDays número de días ya validado de antelación para la generación
     */
    void changeNoticeDays(int noticeDays) {
        this.noticeDays = noticeDays;
    }

    /**
     * Reprograma de forma explícita el próximo vencimiento previsto.
     *
     * @param nextDueDate nueva fecha ya validada para el próximo mantenimiento preventivo
     */
    void scheduleNextDueDate(LocalDate nextDueDate) {
        this.nextDueDate = nextDueDate;
    }

    /**
     * Suma el intervalo configurado al vencimiento para el que se acaba de generar un preventivo.
     */
    void advanceNextDueDate() {
        nextDueDate = nextDueDate.plusDays(intervalDays);
    }

    /**
     * Comprueba el estado de la asignación, el plan y la máquina para generar preventivos.
     *
     * @return {@code true} si la asignación y el plan están activos y la máquina está en estado ACTIVE
     */
    public boolean isGenerationEnabled() {
        return active
                && preventivePlan.isActive()
                && machine.getStatus() == MachineStatus.ACTIVE;
    }

    /**
     * Calcula el primer día elegible restando los días de aviso al próximo vencimiento.
     * La generación también depende del estado de la asignación, el plan y la máquina.
     *
     * @return primera fecha en que puede generarse el preventivo si la asignación, el plan y la máquina lo permiten
     */
    public LocalDate firstEligibleGenerationDate() {
        return nextDueDate.minusDays(noticeDays);
    }

    /**
     * Marca la asignación como activa para que el generador pueda evaluarla.
     */
    void activate() {
        this.active = true;
    }

    /**
     * Desactiva la asignación sin eliminar su configuración ni los mantenimientos ya generados.
     */
    void deactivate() {
        this.active = false;
    }

    /**
     * Establece las fechas de creación y de última actualización antes de persistir la
     * asignación.
     */
    @PrePersist
    private void onPersist() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    /**
     * Actualiza la fecha de última modificación antes de actualizar la asignación persistida.
     */
    @PreUpdate
    private void onUpdate() {
        updatedAt = Instant.now();
    }
}
