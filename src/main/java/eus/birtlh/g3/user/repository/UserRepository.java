package eus.birtlh.g3.user.repository;

import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de usuarios.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Busca un usuario por coincidencia exacta de su dirección de correo electrónico.
     *
     * @param email dirección de correo electrónico ya normalizada por el solicitante
     * @return usuario encontrado o un {@link Optional} vacío si no existe
     */
    Optional<User> findByEmail(String email);

    /**
     * Busca usuarios cuyo código funcional contiene el texto indicado, sin distinguir entre
     * mayúsculas y minúsculas.
     *
     * @param code     texto que debe contener el código funcional
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de usuarios coincidentes, que puede estar vacía
     */
    Page<User> findByUserCodeContainingIgnoreCase(String code, Pageable pageable);

    /**
     * Busca usuarios cuyo correo electrónico contiene el texto indicado, sin distinguir
     * mayúsculas de minúsculas.
     *
     * @param email    texto que debe contener el correo electrónico
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de usuarios coincidentes; puede no contener resultados
     */
    Page<User> findByEmailContainingIgnoreCase(String email, Pageable pageable);

    /**
     * Busca usuarios según el estado de habilitación de su cuenta.
     *
     * @param enabled  {@code true} para cuentas habilitadas y {@code false} para cuentas deshabilitadas
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de usuarios con el estado indicado; puede no contener resultados
     */
    Page<User> findByEnabled(boolean enabled, Pageable pageable);

    /**
     * Busca usuarios según el rol que tienen asignado.
     *
     * @param role     rol con el que filtrar los usuarios
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de usuarios con el rol indicado; puede no contener resultados
     */
    Page<User> findByRole(Role role, Pageable pageable);

    /**
     * Busca usuarios habilitados según el rol que tienen asignado.
     *
     * @param role     rol con el que filtrar los usuarios habilitados
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de usuarios habilitados con el rol indicado; puede no contener resultados
     */
    Page<User> findByRoleAndEnabledTrue(Role role, Pageable pageable);

    /**
     * Busca todos los usuarios habilitados con el rol indicado.
     *
     * @param role rol con el que filtrar los usuarios habilitados
     * @return lista de usuarios habilitados con el rol indicado. Puede estar vacía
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
     * Comprueba si ya existe un usuario con el código funcional indicado.
     *
     * @param userCode código funcional normalizado que se desea comprobar
     * @return {@code true} si el código ya está asignado; {@code false} en caso contrario
     */
    boolean existsByUserCode(String userCode);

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
     * @param id    ID del usuario que se excluye de la comprobación
     * @return {@code true} si el correo pertenece a otro usuario; {@code false} en caso contrario
     */
    boolean existsByEmailAndIdNot(String email, Long id);
}
