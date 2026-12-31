package eus.birtlh.g3.common.exception;

import eus.birtlh.g3.auth.exception.LoginTemporarilyBlockedException;
import eus.birtlh.g3.common.dto.ApiErrorResponse;
import eus.birtlh.g3.dashboard.exception.InvalidDashboardDateRangeException;
import eus.birtlh.g3.incident.exception.IncidentAccessDeniedException;
import eus.birtlh.g3.incident.exception.IncidentActionNotFoundException;
import eus.birtlh.g3.incident.exception.IncidentActionRequiredException;
import eus.birtlh.g3.incident.exception.IncidentNotFoundException;
import eus.birtlh.g3.incident.exception.InvalidIncidentStatusTransitionException;
import eus.birtlh.g3.incident.exception.MaintenanceTechnicianNotAssignedToIncidentException;
import eus.birtlh.g3.incident.exception.UserIsNotMaintenanceTechnicianException;
import eus.birtlh.g3.machine.exception.AssetCodeAlreadyInUseException;
import eus.birtlh.g3.machine.exception.MachineNotActiveException;
import eus.birtlh.g3.machine.exception.MachineNotFoundException;
import eus.birtlh.g3.machine.exception.SerialNumberAlreadyInUseException;
import eus.birtlh.g3.preventive.exception.assignment.InspectorDisabledException;
import eus.birtlh.g3.preventive.exception.assignment.InspectorNotAssignedToPreventiveException;
import eus.birtlh.g3.preventive.exception.assignment.PreventivePlanAssignmentAlreadyExistsException;
import eus.birtlh.g3.preventive.exception.assignment.PreventivePlanAssignmentNotFoundException;
import eus.birtlh.g3.preventive.exception.execution.InvalidPreventiveDateRangeException;
import eus.birtlh.g3.preventive.exception.execution.InvalidPreventiveStatusTransitionException;
import eus.birtlh.g3.preventive.exception.execution.PreventiveNotFoundException;
import eus.birtlh.g3.preventive.exception.execution.PreventiveWorkReportRequiredException;
import eus.birtlh.g3.preventive.exception.execution.UserIsNotInspectorException;
import eus.birtlh.g3.preventive.exception.plan.PreventivePlanInactiveException;
import eus.birtlh.g3.preventive.exception.plan.PreventivePlanNotFoundException;
import eus.birtlh.g3.user.exception.AdministrativeAccountProtectionException;
import eus.birtlh.g3.user.exception.EmailAlreadyInUseException;
import eus.birtlh.g3.user.exception.UserAccessDeniedException;
import eus.birtlh.g3.user.exception.UserNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Convierte en respuestas de error HTTP las excepciones que surgen al procesar solicitudes REST en Spring MVC.
 */
@RestControllerAdvice
@Slf4j
@SuppressWarnings("unused")
public class GlobalExceptionHandler {

    // Excepciones de dominio.
    // TODO: Extraer un auxiliar privado para generar la respuesta a partir del estado HTTP y el mensaje.

    /**
     * Devuelve una respuesta HTTP 400 cuando el rango de fechas de una consulta preventiva no es
     * válido.
     *
     * @param ex excepción que identifica el rango de fechas inválido
     * @return respuesta de error con estado HTTP 400
     */
    @ExceptionHandler(InvalidPreventiveDateRangeException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidPreventiveDateRangeException(
            @NonNull InvalidPreventiveDateRangeException ex
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 400 cuando falta una fecha del periodo del dashboard o el rango está invertido.
     *
     * @param ex excepción que identifica el motivo del rechazo
     * @return respuesta de error con estado HTTP 400 y el motivo
     */
    @ExceptionHandler(InvalidDashboardDateRangeException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidDashboardDateRangeException(
            @NonNull InvalidDashboardDateRangeException ex
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 400 cuando el usuario seleccionado para una asignación no tiene
     * el rol de inspector.
     *
     * @param ex excepción que identifica el rol no válido para la asignación
     * @return respuesta de error con estado HTTP 400
     */
    @ExceptionHandler(UserIsNotInspectorException.class)
    public ResponseEntity<ApiErrorResponse> handleUserIsNotInspectorException(
            @NonNull UserIsNotInspectorException ex
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 400 cuando el inspector seleccionado para una asignación está
     * deshabilitado.
     *
     * @param ex excepción que identifica el estado no válido del inspector
     * @return respuesta de error con estado HTTP 400
     */
    @ExceptionHandler(InspectorDisabledException.class)
    public ResponseEntity<ApiErrorResponse> handleInspectorDisabledException(
            @NonNull InspectorDisabledException ex
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 400 cuando el usuario seleccionado para una asignación no es
     * un técnico de mantenimiento habilitado.
     *
     * @param ex excepción que identifica el rol o estado no válido del técnico
     * @return respuesta de error con estado HTTP 400
     */
    // TODO: Adaptar el manejador al renombrado a MaintenanceTechnicianNotEligibleException.
    @ExceptionHandler(UserIsNotMaintenanceTechnicianException.class)
    public ResponseEntity<ApiErrorResponse> handleUserIsNotMaintenanceTechnicianException(
            @NonNull UserIsNotMaintenanceTechnicianException ex
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 400 cuando se intenta completar un preventivo sin registrar
     * el trabajo realizado.
     *
     * @param ex excepción que identifica la ausencia del informe de trabajo
     * @return respuesta de error con estado HTTP 400
     */
    @ExceptionHandler(PreventiveWorkReportRequiredException.class)
    public ResponseEntity<ApiErrorResponse> handlePreventiveWorkReportRequiredException(
            @NonNull PreventiveWorkReportRequiredException ex
    ) {
        return ResponseEntity.badRequest()
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve HTTP 400 si falta una actuación para la primera resolución o una posterior al rechazo.
     *
     * @param ex excepción que identifica la actuación requerida para resolver la incidencia
     * @return respuesta de error con estado HTTP 400
     */
    @ExceptionHandler(IncidentActionRequiredException.class)
    public ResponseEntity<ApiErrorResponse> handleIncidentActionRequiredException(
            @NonNull IncidentActionRequiredException ex
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 403 cuando el usuario autenticado no puede realizar una
     * operación sobre usuarios.
     *
     * @param ex excepción que identifica la falta de autorización del usuario autenticado
     * @return respuesta de error con estado HTTP 403
     */
    @ExceptionHandler(UserAccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleUserAccessDeniedException(
            @NonNull UserAccessDeniedException ex
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 403 cuando un inspector intenta operar un preventivo que no
     * tiene asignado.
     *
     * @param ex excepción que identifica la falta de asignación del inspector autenticado
     * @return respuesta de error con estado HTTP 403
     */
    @ExceptionHandler(InspectorNotAssignedToPreventiveException.class)
    public ResponseEntity<ApiErrorResponse> handleInspectorNotAssignedToPreventiveException(
            @NonNull InspectorNotAssignedToPreventiveException ex
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 403 cuando el usuario autenticado carece de permiso
     * para consultar o gestionar la incidencia.
     *
     * @param ex excepción que identifica la falta de autorización sobre la incidencia
     * @return respuesta de error con estado HTTP 403
     */
    @ExceptionHandler(IncidentAccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleIncidentAccessDeniedException(
            @NonNull IncidentAccessDeniedException ex
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 403 cuando un técnico intenta operar una incidencia que no
     * tiene asignada.
     *
     * @param ex excepción que identifica la falta de asignación del técnico autenticado
     * @return respuesta de error con estado HTTP 403
     */
    @ExceptionHandler(MaintenanceTechnicianNotAssignedToIncidentException.class)
    public ResponseEntity<ApiErrorResponse> handleMaintenanceTechnicianNotAssignedToIncidentException(
            @NonNull MaintenanceTechnicianNotAssignedToIncidentException ex
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 404 cuando no existe el usuario solicitado.
     *
     * @param ex excepción que identifica el usuario no encontrado
     * @return respuesta de error con estado HTTP 404
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleUserNotFoundException(
            @NonNull UserNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 404 cuando no existe la máquina solicitada.
     *
     * @param ex excepción que identifica la máquina no encontrada
     * @return respuesta de error con estado HTTP 404
     */
    @ExceptionHandler(MachineNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleMachineNotFoundException(
            @NonNull MachineNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 404 cuando no existe el plan preventivo solicitado.
     *
     * @param ex excepción que identifica el plan preventivo no encontrado
     * @return respuesta de error con estado HTTP 404
     */
    @ExceptionHandler(PreventivePlanNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handlePreventivePlanNotFoundException(
            @NonNull PreventivePlanNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 404 cuando no existe la asignación preventiva solicitada.
     *
     * @param ex excepción que identifica la asignación preventiva no encontrada
     * @return respuesta de error con estado HTTP 404
     */
    @ExceptionHandler(PreventivePlanAssignmentNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handlePreventivePlanAssignmentNotFoundException(
            @NonNull PreventivePlanAssignmentNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 404 cuando no existe el preventivo solicitado.
     *
     * @param ex excepción que identifica el preventivo no encontrado
     * @return respuesta de error con estado HTTP 404
     */
    @ExceptionHandler(PreventiveNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handlePreventiveNotFoundException(
            @NonNull PreventiveNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 404 cuando no existe la incidencia solicitada.
     *
     * @param ex excepción que identifica la incidencia no encontrada
     * @return respuesta de error con estado HTTP 404
     */
    @ExceptionHandler(IncidentNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleIncidentNotFoundException(
            @NonNull IncidentNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 404 cuando no se encuentra la actuación solicitada.
     *
     * @param ex excepción que identifica la actuación buscada
     * @return respuesta de error con estado HTTP 404
     */
    @ExceptionHandler(IncidentActionNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleIncidentActionNotFoundException(
            @NonNull IncidentActionNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 409 cuando la operación solicitada no es válida para el estado
     * actual del preventivo.
     *
     * @param ex excepción que identifica la transición de estado no permitida
     * @return respuesta de error con estado HTTP 409
     */
    @ExceptionHandler(InvalidPreventiveStatusTransitionException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidPreventiveStatusTransitionException(
            @NonNull InvalidPreventiveStatusTransitionException ex
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 409 cuando la operación solicitada no es válida para el estado
     * actual de la incidencia.
     *
     * @param ex excepción que identifica la transición de estado no permitida
     * @return respuesta de error con estado HTTP 409
     */
    @ExceptionHandler(InvalidIncidentStatusTransitionException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidIncidentStatusTransitionException(
            @NonNull InvalidIncidentStatusTransitionException ex
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 409 cuando una actualización vulnera la protección de una
     * cuenta administrativa.
     *
     * @param ex excepción que identifica la regla administrativa vulnerada
     * @return respuesta de error con estado HTTP 409
     */
    @ExceptionHandler(AdministrativeAccountProtectionException.class)
    public ResponseEntity<ApiErrorResponse> handleAdministrativeAccountProtectionException(
            @NonNull AdministrativeAccountProtectionException ex
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 409 cuando se intenta crear o activar una asignación
     * con un plan preventivo inactivo.
     *
     * @param ex excepción que identifica el plan preventivo inactivo
     * @return respuesta de error con estado HTTP 409
     */
    @ExceptionHandler(PreventivePlanInactiveException.class)
    public ResponseEntity<ApiErrorResponse> handlePreventivePlanInactiveException(
            @NonNull PreventivePlanInactiveException ex
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 409 cuando se intenta crear o activar una asignación
     * con una máquina que no está activa.
     *
     * @param ex excepción que identifica la máquina cuyo estado impide la operación
     * @return respuesta de error con estado HTTP 409
     */
    @ExceptionHandler(MachineNotActiveException.class)
    public ResponseEntity<ApiErrorResponse> handleMachineNotActiveException(
            @NonNull MachineNotActiveException ex
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 409 cuando ya existe una asignación para el mismo plan preventivo
     * y la misma máquina.
     *
     * @param ex excepción que identifica la asignación duplicada
     * @return respuesta de error con estado HTTP 409
     */
    @ExceptionHandler(PreventivePlanAssignmentAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> handlePreventivePlanAssignmentAlreadyExistsException(
            @NonNull PreventivePlanAssignmentAlreadyExistsException ex
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 409 cuando el correo electrónico ya está en uso.
     *
     * @param ex excepción que identifica el conflicto de correo electrónico
     * @return respuesta de error con estado HTTP 409
     */
    @ExceptionHandler(EmailAlreadyInUseException.class)
    public ResponseEntity<ApiErrorResponse> handleEmailAlreadyInUseException(
            @NonNull EmailAlreadyInUseException ex
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 409 cuando el código patrimonial ya está en uso.
     *
     * @param ex excepción que identifica el conflicto de código patrimonial
     * @return respuesta de error con estado HTTP 409
     */
    @ExceptionHandler(AssetCodeAlreadyInUseException.class)
    public ResponseEntity<ApiErrorResponse> handleAssetCodeAlreadyInUseException(
            @NonNull AssetCodeAlreadyInUseException ex
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    /**
     * Devuelve una respuesta HTTP 409 cuando el número de serie ya está en uso.
     *
     * @param ex excepción que identifica el conflicto de número de serie
     * @return respuesta de error con estado HTTP 409
     */
    @ExceptionHandler(SerialNumberAlreadyInUseException.class)
    public ResponseEntity<ApiErrorResponse> handleSerialNumberAlreadyInUseException(
            @NonNull SerialNumberAlreadyInUseException ex
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    // Errores de Spring MVC.
    // TODO: Tratar NoHandlerFoundException y NoResourceFoundException como 404 con el formato de la API.

    /**
     * Devuelve una respuesta HTTP 400 con los errores de validación de un cuerpo de solicitud.
     *
     * @param ex excepción que contiene los errores de validación del DTO recibido
     * @return respuesta de error con estado HTTP 400 y mensajes agrupados por campo
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodArgumentNotValidException(
            @NonNull MethodArgumentNotValidException ex
    ) {
        Map<String, List<String>> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.groupingBy(
                        FieldError::getField,
                        Collectors.mapping(
                                FieldError::getDefaultMessage,
                                Collectors.toList()
                        )
                ));

        return ResponseEntity.badRequest()
                .body(ApiErrorResponse.validation(
                        "La solicitud contiene datos inválidos.",
                        errors
                ));
    }

    /**
     * Devuelve una respuesta HTTP 400 con los errores de validación agrupados por campo del cuerpo
     * o por nombre público del parámetro de la solicitud.
     *
     * @param ex excepción con los errores de los parámetros de ruta, de consulta o del cuerpo
     *           de la solicitud, según la firma del metodo
     * @return respuesta de error con estado HTTP 400 y mensajes agrupados por campo o parámetro
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiErrorResponse> handleHandlerMethodValidationException(
            @NonNull HandlerMethodValidationException ex
    ) {
        // TODO: Distinguir la validación del retorno (500) de la validación de la entrada (400).
        Map<String, List<String>> errors = new LinkedHashMap<>();

        ex.getParameterValidationResults().forEach(result -> {
            if (result instanceof ParameterErrors parameterErrors) {
                parameterErrors.getFieldErrors().forEach(error ->
                        errors.computeIfAbsent(error.getField(), key -> new ArrayList<>())
                                .add(error.getDefaultMessage())
                );
                return;
            }

            var methodParameter = result.getMethodParameter();
            String parameter = methodParameter.getParameterName();
            RequestParam requestParam = methodParameter.getParameterAnnotation(RequestParam.class);
            PathVariable pathVariable = methodParameter.getParameterAnnotation(PathVariable.class);

            if (requestParam != null && !requestParam.name().isBlank()) {
                parameter = requestParam.name();
            } else if (requestParam != null && !requestParam.value().isBlank()) {
                parameter = requestParam.value();
            } else if (pathVariable != null && !pathVariable.name().isBlank()) {
                parameter = pathVariable.name();
            } else if (pathVariable != null && !pathVariable.value().isBlank()) {
                parameter = pathVariable.value();
            }

            String parameterName = parameter;
            result.getResolvableErrors().forEach(error ->
                    errors.computeIfAbsent(parameterName, key -> new ArrayList<>())
                            .add(error.getDefaultMessage())
            );
        });

        return ResponseEntity.badRequest()
                .body(ApiErrorResponse.validation(
                        "La solicitud contiene parámetros inválidos.",
                        errors
                ));
    }

    /**
     * Devuelve una respuesta HTTP 400 cuando falta un parámetro obligatorio de la solicitud.
     *
     * @param ex excepción que identifica el parámetro de consulta o formulario no recibido
     * @return respuesta de error con estado HTTP 400 y un mensaje asociado al parámetro ausente
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingServletRequestParameterException(
            @NonNull MissingServletRequestParameterException ex
    ) {
        return ResponseEntity.badRequest()
                .body(ApiErrorResponse.validation(
                        "La solicitud contiene parámetros inválidos.",
                        Map.of(
                                ex.getParameterName(),
                                List.of("El parámetro es obligatorio.")
                        )
                ));
    }

    /**
     * Devuelve una respuesta HTTP 400 cuando un parámetro no puede convertirse al tipo requerido.
     *
     * @param ex excepción que identifica el parámetro con formato incompatible
     * @return respuesta de error con estado HTTP 400
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodArgumentTypeMismatchException(
            @NonNull MethodArgumentTypeMismatchException ex
    ) {
        return ResponseEntity.badRequest()
                .body(ApiErrorResponse.error("El parámetro '" + ex.getName() + "' tiene un formato inválido."));
    }

    /**
     * Devuelve una respuesta HTTP 400 cuando falta el cuerpo obligatorio de la solicitud
     * o no se puede leer con el formato esperado.
     *
     * @param ex excepción que identifica un cuerpo ausente, un formato inválido o valores incompatibles
     * @return respuesta de error con estado HTTP 400
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex
    ) {
        return ResponseEntity.badRequest()
                .body(ApiErrorResponse.error("El cuerpo de la solicitud no tiene un formato válido."));
    }

    /**
     * Devuelve una respuesta HTTP 405 cuando la ruta no admite el metodo HTTP solicitado.
     *
     * <p>Conserva la cabecera {@code Allow} con los metodos admitidos para el recurso.</p>
     *
     * @param ex excepción que identifica el metodo no admitido y sus metodos alternativos
     * @return respuesta de error con estado HTTP 405 y cabecera {@code Allow}
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleHttpRequestMethodNotSupportedException(
            @NonNull HttpRequestMethodNotSupportedException ex
    ) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(ex.getHeaders())
                .body(ApiErrorResponse.error("El metodo HTTP solicitado no está permitido para este recurso."));
    }

    /**
     * Devuelve una respuesta HTTP 406 cuando el cliente solicita un formato no disponible.
     *
     * <p>Conserva las cabeceras con las representaciones admitidas proporcionadas por Spring.</p>
     *
     * @param ex excepción que identifica una cabecera {@code Accept} incompatible
     * @return respuesta de error con estado HTTP 406 y las representaciones admitidas
     */
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ApiErrorResponse> handleHttpMediaTypeNotAcceptableException(
            @NonNull HttpMediaTypeNotAcceptableException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE)
                .headers(ex.getHeaders())
                .body(ApiErrorResponse.error("La aplicación no puede devolver una respuesta en el formato solicitado."));
    }

    /**
     * Devuelve una respuesta HTTP 415 cuando el tipo de contenido de la solicitud no es admitido.
     *
     * <p>Conserva las cabeceras que Spring proporciona sobre los tipos de contenido admitidos.</p>
     *
     * @param ex excepción que identifica el tipo de contenido no admitido
     * @return respuesta de error con estado HTTP 415 y las cabeceras disponibles
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleHttpMediaTypeNotSupportedException(
            @NonNull HttpMediaTypeNotSupportedException ex
    ) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .headers(ex.getHeaders())
                .body(ApiErrorResponse.error("El tipo de contenido de la solicitud no está admitido."));
    }

    // Errores de autenticación.

    /**
     * Devuelve una respuesta HTTP 401 cuando se rechaza la autenticación durante el inicio de sesión.
     *
     * <p>Usa el mismo mensaje para una cuenta inexistente, una contraseña incorrecta
     * o una cuenta deshabilitada.</p>
     *
     * @param ex excepción de autenticación producida por Spring Security
     * @return respuesta de error con estado HTTP 401
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthenticationException(
            AuthenticationException ex
    ) {
        // TODO: Tratar InternalAuthenticationServiceException como 5xx y coordinarlo con AuthService.
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiErrorResponse.error("Credenciales no válidas."));
    }

    /**
     * Devuelve una respuesta HTTP 429 cuando sigue activo el bloqueo de inicio de sesión
     * para la combinación de correo electrónico y dirección IP.
     *
     * <p>Incluye la cabecera {@code Retry-After} con el tiempo restante hasta el desbloqueo,
     * redondeado hacia arriba a segundos y con un mínimo de un segundo.</p>
     *
     * @param ex excepción que identifica el bloqueo temporal y su instante de finalización
     * @return respuesta de error con estado HTTP 429 y cabecera {@code Retry-After}
     */
    @ExceptionHandler(LoginTemporarilyBlockedException.class)
    public ResponseEntity<ApiErrorResponse> handleLoginTemporarilyBlockedException(
            @NonNull LoginTemporarilyBlockedException ex
    ) {
        long retryAfterSeconds = Math.max(
                1,
                (Duration.between(Instant.now(), ex.getBlockedUntil()).toMillis() + 999) / 1_000
        );

        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, Long.toString(retryAfterSeconds))
                .body(ApiErrorResponse.error(ex.getMessage()));
    }

    // Errores no previstos.

    /**
     * Registra una excepción no prevista y devuelve una respuesta HTTP 500 sin detalles internos.
     *
     * <p>Incluye los errores de contratos internos, como una respuesta sin campos obligatorios,
     * y los conflictos de integridad detectados por la base de datos que carecen de un
     * manejador específico.</p>
     *
     * @param ex excepción no controlada durante la petición
     * @return respuesta de error genérica con estado HTTP 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleException(
            Exception ex
    ) {
        log.error("Error no controlado durante la petición.", ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiErrorResponse.error("Error interno del servidor."));
    }
}
