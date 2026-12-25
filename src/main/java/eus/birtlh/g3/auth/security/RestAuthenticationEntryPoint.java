package eus.birtlh.g3.auth.security;

import eus.birtlh.g3.common.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Genera la respuesta HTTP 401 cuando Spring Security rechaza una petición por falta
 * de un token de acceso válido.
 */
@Component
@RequiredArgsConstructor
@NullMarked
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    /**
     * Escribe la respuesta HTTP 401 en JSON con un mensaje genérico de autenticación.
     *
     * @param request                 petición HTTP rechazada por Spring Security
     * @param response                respuesta HTTP en la que se escribe el error
     * @param authenticationException excepción de autenticación producida por Spring Security
     * @throws IOException si no se puede escribir la respuesta JSON
     */
    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authenticationException
    ) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        // TODO: Añadir la cabecera WWW-Authenticate: Bearer y documentarla en el Javadoc de commence().
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        objectMapper.writeValue(
                response.getOutputStream(),
                ApiErrorResponse.error("No se ha proporcionado un token de acceso válido.")
        );
    }
}
