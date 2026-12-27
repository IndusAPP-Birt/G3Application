package eus.birtlh.g3.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Representación de un usuario para Spring Security. Usa el correo electrónico como nombre de
 * usuario, el rol como autoridad y el estado de habilitación de la cuenta.
 */
@NullMarked
public final class UserPrincipal implements UserDetails {

    @Getter
    private final Long id;

    private final String email;
    private final String passwordHash;

    @Getter
    private final Role role;

    private final boolean enabled;

    @Contract(pure = true)
    private UserPrincipal(
            Long id,
            String email,
            String passwordHash,
            Role role,
            boolean enabled
    ) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.enabled = enabled;
    }

    /**
     * Construye el principal de Spring Security a partir de un usuario.
     *
     * @param user usuario persistido
     * @return principal de Spring Security
     */
    @Contract("_ -> new")
    static UserPrincipal from(User user) {
        return new UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getPasswordHashForAuthentication(),
                user.getRole(),
                user.isEnabled()
        );
    }

    /**
     * Devuelve la autoridad correspondiente al rol asignado al usuario.
     *
     * @return colección inmutable con la autoridad del usuario
     */
    @Contract(" -> new")
    @Override
    public @Unmodifiable Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.name()));
    }

    /**
     * Devuelve el hash de la contraseña para que Spring Security verifique las credenciales.
     * La anotación {@link JsonIgnore} excluye el hash de la representación JSON.
     *
     * @return hash BCrypt de la contraseña
     */
    @Contract(pure = true)
    @Override
    @JsonIgnore
    public String getPassword() {
        return passwordHash;
    }

    /**
     * Usa el correo electrónico como nombre de usuario en Spring Security.
     *
     * @return dirección de correo electrónico del usuario
     */
    @Contract(pure = true)
    @Override
    public String getUsername() {
        return email;
    }

    /**
     * Indica si la cuenta está habilitada.
     *
     * @return {@code true} para una cuenta habilitada y {@code false} para una cuenta deshabilitada
     */
    @Contract(pure = true)
    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
