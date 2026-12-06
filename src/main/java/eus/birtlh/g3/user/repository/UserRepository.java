package eus.birtlh.g3.user.repository;

import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de persistencia para la entidad {@link User}.
 *
 * <p>Hereda las operaciones CRUD proporcionadas por Spring Data JPA.</p>
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Comprueba si ya existe un usuario con el código funcional indicado.
     *
     * @param userCode código funcional normalizado que se desea comprobar
     * @return {@code true} si el código ya está asignado; {@code false} en caso contrario
     */
    boolean existsByUserCode(String userCode);

    /**
     * Busca un usuario por su código funcional único.
     *
     * @param userCode código funcional normalizado que identifica al usuario
     * @return usuario encontrado o un {@link Optional} vacío si no existe
     */
    Optional<User> findByUserCode(String userCode);

    /**
     * Busca un usuario por su dirección de correo electrónico normalizada.
     *
     * @param email dirección de correo electrónico que identifica al usuario
     * @return usuario encontrado o un {@link Optional} vacío si no existe
     */
    Optional<User> findByEmail(String email);

    /**
     * Busca usuarios cuyo correo electrónico contiene el texto indicado, sin distinguir
     * mayúsculas de minúsculas.
     *
     * @param email término parcial normalizado con el que filtrar
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de usuarios coincidentes; puede no contener resultados
     */
    Page<User> findByEmailContainingIgnoreCase(String email, Pageable pageable);

    /**
     * Busca usuarios según su estado de acceso.
     *
     * @param enabled {@code true} para usuarios habilitados; {@code false} para deshabilitados
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de usuarios con el estado indicado; puede no contener resultados
     */
    Page<User> findByEnabled(boolean enabled, Pageable pageable);

    /**
     * Busca usuarios según el rol que tienen asignado.
     *
     * @param role rol con el que filtrar los usuarios
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de usuarios con el rol indicado; puede no contener resultados
     */
    Page<User> findByRole(Role role, Pageable pageable);

    /**
     * Busca usuarios habilitados según el rol que tienen asignado.
     *
     * @param role rol con el que filtrar los usuarios habilitados
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de usuarios habilitados con el rol indicado; puede no contener resultados
     */
    Page<User> findByRoleAndEnabledTrue(Role role, Pageable pageable);

    /**
     * Busca todos los usuarios habilitados con el rol indicado.
     *
     * @param role rol con el que filtrar los usuarios habilitados
     * @return usuarios habilitados que tienen el rol solicitado; puede no contener resultados
     */
    List<User> findAllByRoleAndEnabledTrue(Role role);

    /**
     * Cuenta los usuarios habilitados que tienen asignado el rol indicado.
     *
     * @param role rol de los usuarios habilitados que se desea contar
     * @return número de usuarios habilitados con el rol indicado
     */
    long countByRoleAndEnabledTrue(Role role);

    /**
     * Comprueba si ya existe un usuario con la dirección de correo electrónico indicada.
     *
     * @param email dirección de correo electrónico normalizada que se desea comprobar
     * @return {@code true} si el correo ya está asignado a un usuario; {@code false} en caso
     * contrario
     */
    boolean existsByEmail(String email);

    /**
     * Comprueba si el correo electrónico ya está asignado a un usuario distinto del indicado.
     *
     * @param email dirección de correo electrónico normalizada que se desea comprobar
     * @param id identificador del usuario que se excluye de la comprobación
     * @return {@code true} si el correo pertenece a otro usuario; {@code false} en caso contrario
     */
    boolean existsByEmailAndIdNot(String email, Long id);
}
