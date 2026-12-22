package eus.birtlh.g3.config;

import eus.birtlh.g3.auth.config.JwtRolesConverter;
import eus.birtlh.g3.auth.security.RestAccessDeniedHandler;
import eus.birtlh.g3.auth.security.RestAuthenticationEntryPoint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configura CORS, autenticación y reglas de acceso HTTP de la aplicación.
 */
@Configuration
public class SecurityConfig {

    /**
     * Configura CORS para las rutas bajo {@code /api/**}.
     *
     * <p>Spring Security procesa las solicitudes preliminares CORS antes de autenticar.
     * Los orígenes permitidos pueden enviar la cabecera {@code Authorization} y leer
     * la cabecera {@code Location} de la respuesta.</p>
     *
     * @param allowedOrigins orígenes permitidos separados por comas, configurados en
     *                       {@code security.cors.allowed-origins} mediante {@code CORS_ALLOWED_ORIGINS}
     * @return configuración CORS para las rutas bajo {@code /api/**}
     */
    @Bean
    UrlBasedCorsConfigurationSource corsConfigurationSource(
            @Value("${security.cors.allowed-origins}") String allowedOrigins
    ) {
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::strip)
                .filter(origin -> !origin.isEmpty())
                .toList();

        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(origins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuration.setExposedHeaders(List.of("Location"));
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }

    /**
     * Construye la cadena de filtros que autentica las peticiones y aplica las reglas de acceso.
     *
     * <p>La autenticación de las peticiones protegidas usa JWT sin mantener una sesión en el
     * servidor. Cada regla define el acceso según la ruta, el método HTTP o el rol de usuario.
     * Las peticiones que no coinciden con ninguna regla se deniegan.</p>
     *
     * @param http                     configurador de seguridad HTTP de Spring Security
     * @param jwtRolesConverter        conversor del rol del JWT a una autoridad de Spring Security
     * @param authenticationEntryPoint generador de la respuesta JSON HTTP 401
     * @param accessDeniedHandler      generador de la respuesta JSON HTTP 403
     * @return cadena de filtros con validación JWT y reglas de autorización configuradas
     * @throws Exception si Spring Security no puede construir la cadena de filtros
     */
    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtRolesConverter jwtRolesConverter,
            RestAuthenticationEntryPoint authenticationEntryPoint,
            RestAccessDeniedHandler accessDeniedHandler
    ) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/actuator", "/actuator/**").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/me").hasAnyAuthority("ROLE_INSPECTOR", "ROLE_MAINTENANCE_TECHNICIAN")
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/admin").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/admin/by-location").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/admin/incidents/closed-by-month").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/admin/incidents/weekly-activity").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/admin/preventives/generation-forecast").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/admin/preventives/completed-by-month").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/admin/preventives/weekly-activity").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/admin/incidents/closure-time").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/admin/incidents/by-machine").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/admin/preventives/compliance-by-month").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/users/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/users/active-by-role").hasAnyAuthority("ROLE_ADMINISTRATOR", "ROLE_INSPECTOR")
                        .requestMatchers("/api/users", "/api/users/**").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/machines/by-asset-code").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/machines", "/api/machines/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/machines").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.PUT, "/api/machines/**").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers("/api/preventive-plans", "/api/preventive-plans/**").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers("/api/preventive-plan-assignments", "/api/preventive-plan-assignments/**").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(
                                "/api/preventives/me",
                                "/api/preventives/me/by-code",
                                "/api/preventives/me/by-status"
                        ).hasAuthority("ROLE_INSPECTOR")
                        .requestMatchers(HttpMethod.GET, "/api/preventives/statuses").hasAnyAuthority("ROLE_ADMINISTRATOR", "ROLE_INSPECTOR")
                        .requestMatchers(HttpMethod.GET, "/api/preventives/by-code").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/preventives/by-machine/*",
                                "/api/incidents/by-machine/*"
                        ).hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/preventives/{preventiveId:[+-]?[0-9]+}/incidents").hasAnyAuthority("ROLE_ADMINISTRATOR", "ROLE_INSPECTOR")
                        .requestMatchers(HttpMethod.GET, "/api/preventives", "/api/preventives/**").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.POST, "/api/preventives/generate").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.PUT, "/api/preventives/*/assignment").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.PUT, "/api/preventives/*/start", "/api/preventives/*/work-performed", "/api/preventives/*/completion").hasAuthority("ROLE_INSPECTOR")
                        .requestMatchers(HttpMethod.GET, "/api/incidents/severities", "/api/incidents/statuses").hasAnyAuthority("ROLE_ADMINISTRATOR", "ROLE_INSPECTOR", "ROLE_MAINTENANCE_TECHNICIAN")
                        .requestMatchers(HttpMethod.GET, "/api/incidents", "/api/incidents/by-code").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/incidents/me",
                                "/api/incidents/me/by-code",
                                "/api/incidents/me/by-status",
                                "/api/incidents/me/by-severity"
                        ).hasAuthority("ROLE_MAINTENANCE_TECHNICIAN")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/incidents/reported-by-me",
                                "/api/incidents/reported-by-me/by-code",
                                "/api/incidents/reported-by-me/by-status",
                                "/api/incidents/reported-by-me/by-severity",
                                "/api/incidents/managed-by-me",
                                "/api/incidents/managed-by-me/by-code",
                                "/api/incidents/managed-by-me/by-status",
                                "/api/incidents/managed-by-me/by-severity"
                        ).hasAuthority("ROLE_INSPECTOR")
                        .requestMatchers(HttpMethod.GET, "/api/incidents/by-reporter/**").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/incidents/by-technician/**").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/incidents/by-status", "/api/incidents/by-severity").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/incidents/*/actions/*", "/api/incidents/actions/by-code").hasAnyAuthority("ROLE_ADMINISTRATOR", "ROLE_INSPECTOR", "ROLE_MAINTENANCE_TECHNICIAN")
                        .requestMatchers(HttpMethod.GET, "/api/incidents/*").hasAnyAuthority("ROLE_ADMINISTRATOR", "ROLE_INSPECTOR", "ROLE_MAINTENANCE_TECHNICIAN")
                        .requestMatchers(HttpMethod.POST, "/api/preventives/*/incidents").hasAuthority("ROLE_INSPECTOR")
                        .requestMatchers(HttpMethod.PUT, "/api/incidents/*/responsible-inspector").hasAuthority("ROLE_ADMINISTRATOR")
                        .requestMatchers(HttpMethod.PUT, "/api/incidents/*/assignment", "/api/incidents/*/close", "/api/incidents/*/reject-resolution").hasAuthority("ROLE_INSPECTOR")
                        .requestMatchers(HttpMethod.PUT, "/api/incidents/*/start", "/api/incidents/*/resolve").hasAuthority("ROLE_MAINTENANCE_TECHNICIAN")
                        .requestMatchers(HttpMethod.POST, "/api/incidents/*/actions").hasAuthority("ROLE_MAINTENANCE_TECHNICIAN")
                        .anyRequest().denyAll()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(
                                jwtAuthenticationConverter(jwtRolesConverter)
                        ))
                        .authenticationEntryPoint(authenticationEntryPoint)
                )
                .build();
    }

    /**
     * Configura la conversión del rol de un JWT validado en una autoridad de Spring Security.
     *
     * @param jwtRolesConverter conversor del atributo {@code role} del token
     * @return conversor que incorpora la autoridad del rol a la autenticación
     */
    private JwtAuthenticationConverter jwtAuthenticationConverter(
            JwtRolesConverter jwtRolesConverter
    ) {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwtRolesConverter);
        return converter;
    }

    /**
     * Obtiene el gestor que comprueba las credenciales de inicio de sesión.
     *
     * @param configuration configuración de autenticación de Spring Security
     * @return gestor encargado de autenticar las credenciales recibidas
     * @throws Exception si Spring Security no puede obtener el gestor configurado
     */
    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * Proporciona el codificador que genera y verifica los hashes BCrypt de las contraseñas.
     *
     * @return codificador de contraseñas BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
