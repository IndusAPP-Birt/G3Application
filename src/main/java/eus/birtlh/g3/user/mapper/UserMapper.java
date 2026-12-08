package eus.birtlh.g3.user.mapper;

import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.dto.UserResponse;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Convierte usuarios en perfiles de respuesta de la API.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UserMapper {

    /**
     * Construye el perfil de respuesta del usuario.
     *
     * @param user usuario con ID
     * @return perfil del usuario
     * @throws IllegalArgumentException si el usuario es nulo o carece de ID
     */
    public static UserResponse toResponse(User user) {
        if (user == null) {
            throw new IllegalArgumentException("El usuario es obligatorio.");
        }

        if (user.getId() == null) {
            throw new IllegalArgumentException("El usuario debe tener un ID.");
        }

        return new UserResponse(
                user.getId(),
                user.getUserCode(),
                user.getName(),
                user.getLastName(),
                user.getEmail(),
                RoleMapper.toResponse(user.getRole()),
                user.isEnabled(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
