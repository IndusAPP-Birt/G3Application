package eus.birtlh.g3.user.mapper;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.user.Role;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

/**
 * Convierte roles de usuario en opciones de catálogo.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RoleMapper {

    /**
     * Devuelve el código y la descripción del rol.
     *
     * @param role rol que se desea exponer
     * @return opción de catálogo correspondiente al rol
     * @throws IllegalArgumentException si el rol es {@code null}
     */
    @Contract("null -> fail; !null -> new")
    public static @NonNull CatalogOptionResponse toResponse(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("El rol es obligatorio.");
        }

        String description = switch (role) {
            case ROLE_ADMINISTRATOR -> "Administrador";
            case ROLE_INSPECTOR -> "Inspector";
            case ROLE_MAINTENANCE_TECHNICIAN -> "Técnico de mantenimiento";
        };

        return new CatalogOptionResponse(role.name(), description);
    }
}
