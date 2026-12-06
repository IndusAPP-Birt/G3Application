package eus.birtlh.g3.preventive;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Entidad persistente que representa una plantilla de mantenimiento preventivo.
 * Cada plan dispone de un código funcional único e inmutable asignado durante el alta.
 *
 * <p>El plan es independiente de los activos y contiene el nombre y las acciones preventivas
 * descritas que deben aplicarse. La asignación a una máquina, su planificación y la generación
 * de mantenimientos concretos corresponden a entidades y casos de uso separados. La validación
 * de entrada se realiza en los DTOs; por ello, el constructor y los métodos que modifican el
 * estado tienen visibilidad de paquete y solo los casos de uso del módulo {@code preventive}
 * pueden utilizarlos.</p>
 */
@Entity
@Table(
        name = "preventive_plans",
        indexes = {
                @Index(name = "preventive_plans_code_key", columnList = "preventive_plan_code", unique = true)
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PreventivePlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "preventive_plan_code", nullable = false, updatable = false, length = 10)
    private String preventivePlanCode;

    @Column(nullable = false, length = PreventiveValidationConstraints.MAX_NAME_LENGTH)
    private String name;

    @Column(length = PreventiveValidationConstraints.MAX_DESCRIPTION_LENGTH)
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Crea una plantilla activa con el código generado por el servicio y los datos del DTO.
     *
     * @param preventivePlanCode código funcional generado para la plantilla
     * @param name nombre descriptivo de la plantilla
     * @param description acciones preventivas o instrucciones; puede ser {@code null}
     */
    PreventivePlan(
            String preventivePlanCode,
            String name,
            String description
    ) {
        this.preventivePlanCode = preventivePlanCode;
        this.name = name;
        this.description = description;
    }

    /**
     * Establece las fechas de creación y de última actualización antes de persistir el plan.
     */
    @PrePersist
    private void onPersist() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    /**
     * Actualiza la fecha de última modificación antes de actualizar el plan persistido.
     */
    @PreUpdate
    private void onUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * Cambia el nombre descriptivo del plan.
     *
     * @param name nombre ya validado
     */
    void changeName(String name) {
        this.name = name;
    }

    /**
     * Cambia las instrucciones o descripción del plan.
     *
     * @param description descripción ya validada; puede ser {@code null}
     */
    void changeDescription(String description) {
        this.description = description;
    }

    /**
     * Activa la plantilla para que pueda asignarse a activos.
     */
    void activate() {
        this.active = true;
    }

    /**
     * Desactiva la plantilla sin eliminar su configuración ni afectar a los mantenimientos ya
     * generados.
     */
    void deactivate() {
        active = false;
    }
}
