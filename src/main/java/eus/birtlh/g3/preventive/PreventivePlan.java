package eus.birtlh.g3.preventive;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;

import java.time.Instant;

/**
 * Define una plantilla de mantenimiento preventivo con un código funcional único e inmutable.
 */
@Entity
@Table(
        name = "preventive_plans",
        indexes = {
                @Index(
                        name = "preventive_plans_code_key",
                        columnList = "preventive_plan_code",
                        unique = true
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PreventivePlan {

    // TODO: Valorar añadir @Version para detectar actualizaciones concurrentes del mismo plan.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "preventive_plan_code",
            nullable = false,
            updatable = false,
            length = 10
    )
    private String preventivePlanCode;

    @Column(nullable = false, length = PreventiveValidationConstraints.MAX_NAME_LENGTH)
    private String name;

    @Column(length = PreventiveValidationConstraints.MAX_DESCRIPTION_LENGTH)
    private String description;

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
     * Crea un plan activo con el código funcional generado para el alta.
     *
     * @param preventivePlanCode código funcional generado para la plantilla
     * @param name               nombre descriptivo de la plantilla
     * @param description        instrucciones del plan, que pueden ser nulas
     */
    @Contract(pure = true)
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
     * @param description nueva descripción del plan, que puede ser nula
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
     * generados. Un plan inactivo queda excluido de la generación de nuevos preventivos.
     */
    void deactivate() {
        active = false;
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
}
