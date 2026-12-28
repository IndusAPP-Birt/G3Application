package eus.birtlh.g3.machine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import java.time.LocalDate;

/**
 * Representa una máquina industrial registrada.
 */
@Entity
@Table(
        name = "machines",
        indexes = {
                @Index(
                        name = "machines_asset_code_key",
                        columnList = "asset_code",
                        unique = true
                ),
                @Index(
                        name = "machines_serial_number_key",
                        columnList = "serial_number",
                        unique = true
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Machine {

    // TODO: Valorar añadir @Version para detectar actualizaciones concurrentes de la misma máquina.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "asset_code",
            nullable = false,
            length = MachineValidationConstraints.MAX_ASSET_CODE_LENGTH
    )
    private String assetCode;

    @Column(nullable = false, length = MachineValidationConstraints.MAX_NAME_LENGTH)
    private String name;

    @Column(length = MachineValidationConstraints.MAX_MANUFACTURER_LENGTH)
    private String manufacturer;

    @Column(length = MachineValidationConstraints.MAX_MODEL_LENGTH)
    private String model;

    @Column(name = "serial_number", length = MachineValidationConstraints.MAX_SERIAL_NUMBER_LENGTH)
    private String serialNumber;

    @Column(length = MachineValidationConstraints.MAX_LOCATION_LENGTH)
    private String location;

    @Column(
            name = "commissioned_at",
            nullable = false,
            updatable = false
    )
    private LocalDate commissionedAt;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private MachineStatus status;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Crea una máquina industrial en estado {@link MachineStatus#ACTIVE}.
     *
     * @param assetCode      código patrimonial único de la máquina
     * @param name           nombre descriptivo de la máquina
     * @param manufacturer   fabricante de la máquina, opcional
     * @param model          modelo de la máquina, opcional
     * @param serialNumber   número de serie de la máquina, opcional y único si se indica
     * @param location       ubicación de la máquina, opcional
     * @param commissionedAt fecha de puesta en servicio, que se conserva tras el alta
     */
    @Contract(pure = true)
    Machine(
            String assetCode,
            String name,
            String manufacturer,
            String model,
            String serialNumber,
            String location,
            LocalDate commissionedAt
    ) {
        this.assetCode = assetCode;
        this.name = name;
        this.manufacturer = manufacturer;
        this.model = model;
        this.serialNumber = serialNumber;
        this.location = location;
        this.commissionedAt = commissionedAt;
        this.status = MachineStatus.ACTIVE;
    }

    /**
     * Corrige el código patrimonial de la máquina.
     *
     * @param assetCode nuevo código patrimonial normalizado
     */
    void changeAssetCode(String assetCode) {
        this.assetCode = assetCode;
    }

    /**
     * Cambia el nombre descriptivo de la máquina.
     *
     * @param name nombre ya validado
     */
    void changeName(String name) {
        this.name = name;
    }

    /**
     * Cambia el fabricante de la máquina.
     *
     * @param manufacturer nuevo fabricante de la máquina, opcional
     */
    void changeManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    /**
     * Cambia el modelo de la máquina.
     *
     * @param model nuevo modelo de la máquina, opcional
     */
    void changeModel(String model) {
        this.model = model;
    }

    /**
     * Cambia el número de serie de la máquina.
     *
     * @param serialNumber nuevo número de serie de la máquina, opcional
     */
    void changeSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    /**
     * Cambia la ubicación de la máquina.
     *
     * @param location nueva ubicación de la máquina, opcional
     */
    void changeLocation(String location) {
        this.location = location;
    }

    /**
     * Cambia el estado operativo de la máquina.
     *
     * @param status nuevo estado operativo de la máquina
     */
    void changeStatus(MachineStatus status) {
        this.status = status;
    }

    /**
     * Establece el mismo instante de creación y de última actualización al guardar la máquina
     * por primera vez.
     */
    @PrePersist
    private void onPersist() {
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    /**
     * Registra el instante de la última actualización de la máquina.
     */
    @PreUpdate
    private void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
