package eus.birtlh.g3.user;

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

/**
 * Representa una cuenta de usuario. Cada usuario tiene un ID y un código funcional único e inmutable.
 */
@Entity
@Table(
        name = "users",
        indexes = {
                @Index(
                        name = "users_user_code_key",
                        columnList = "user_code",
                        unique = true
                ),
                @Index(
                        name = "users_email_key",
                        columnList = "email",
                        unique = true
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    // TODO: Valorar añadir @Version para detectar ediciones concurrentes del mismo usuario
    //  y evitar que una actualización sobrescriba a la otra.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "user_code",
            nullable = false,
            updatable = false,
            length = 10
    )
    private String userCode;

    @Column(nullable = false, length = UserValidationConstraints.MAX_NAME_LENGTH)
    private String name;

    @Column(name = "last_name", length = UserValidationConstraints.MAX_LAST_NAME_LENGTH)
    private String lastName;

    @Column(nullable = false, length = UserValidationConstraints.MAX_EMAIL_LENGTH)
    private String email;

    @Column(
            name = "password_hash",
            nullable = false,
            length = UserValidationConstraints.MAX_PASSWORD_HASH_LENGTH
    )
    @Getter(AccessLevel.NONE)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Crea un usuario con la cuenta habilitada.
     *
     * @param userCode     código funcional único e inmutable del usuario
     * @param name         nombre del usuario
     * @param lastName     apellidos del usuario, opcionales
     * @param email        dirección de correo electrónico del usuario, ya normalizada
     * @param passwordHash hash de la contraseña del usuario
     * @param role         rol asignado al usuario
     */
    @Contract(pure = true)
    User(
            String userCode,
            String name,
            String lastName,
            String email,
            String passwordHash,
            Role role
    ) {
        this.userCode = userCode;
        this.name = name;
        this.lastName = lastName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    /**
     * Cambia el nombre del usuario.
     *
     * @param name nombre ya validado
     */
    void changeName(String name) {
        this.name = name;
    }

    /**
     * Cambia los apellidos del usuario.
     *
     * @param lastName nuevos apellidos del usuario, opcionales
     */
    void changeLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Cambia el correo electrónico del usuario.
     *
     * @param email correo electrónico ya validado y normalizado
     */
    void changeEmail(String email) {
        this.email = email;
    }

    /**
     * Cambia el hash de la contraseña del usuario.
     *
     * @param passwordHash nuevo hash de la contraseña
     */
    void changePasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Cambia el rol asignado al usuario.
     *
     * @param role nuevo rol asignado al usuario
     */
    void changeRole(Role role) {
        this.role = role;
    }

    /**
     * Marca la cuenta como habilitada.
     */
    void enable() {
        this.enabled = true;
    }

    /**
     * Marca la cuenta como deshabilitada.
     */
    void disable() {
        this.enabled = false;
    }

    /**
     * Obtiene el hash de la contraseña para construir {@link UserPrincipal}.
     *
     * @return hash BCrypt de la contraseña del usuario
     */
    String getPasswordHashForAuthentication() {
        return passwordHash;
    }

    /**
     * Establece el mismo instante de creación y de última actualización al guardar el usuario
     * por primera vez.
     */
    @PrePersist
    private void onPersist() {
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    /**
     * Registra el instante de la última actualización del usuario.
     */
    @PreUpdate
    private void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
