package eus.birtlh.g3.user;

/**
 * Roles que se pueden asignar a un usuario.
 * El nombre de cada constante se almacena en la base de datos, se devuelve como código
 * en el catálogo de roles de la API y se utiliza como autoridad en Spring Security.
 */
public enum Role {
    ROLE_ADMINISTRATOR,
    ROLE_INSPECTOR,
    ROLE_MAINTENANCE_TECHNICIAN
}
