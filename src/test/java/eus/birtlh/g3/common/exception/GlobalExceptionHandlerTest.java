package eus.birtlh.g3.common.exception;

import eus.birtlh.g3.common.dto.ApiErrorResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class GlobalExceptionHandlerTest {

    private static final String SOLICITUD = "/comun/solicitud";
    private static final String CONSULTA = "/comun/consulta";
    private static final String ERROR = "/comun/error";
    private static final String NOMBRE_OBLIGATORIO = "El nombre es obligatorio.";
    private static final String NOMBRE_CORTO = "El nombre debe tener al menos tres caracteres.";
    private static final String PAGINA_INVALIDA = "La página debe ser 0 o mayor.";
    private static final String PARAMETROS_INVALIDOS = "La solicitud contiene parámetros inválidos.";
    private static final String FORMATO_NO_DISPONIBLE = "La aplicación no puede devolver una respuesta en el formato solicitado.";
    private static final String DETALLE_INTERNO = "Detalle interno de prueba.";

    private final GlobalExceptionHandler manejador = new GlobalExceptionHandler();
    private final MockMvc mockMvc = standaloneSetup(new ControladorDePrueba()).setControllerAdvice(manejador).build();

    @Test
    @DisplayName("El manejador distingue la validación del cuerpo de la validación de parámetros")
    void validacionDeCuerpoOParametros_devuelve400YConservaLosErroresAgrupados() throws Exception {
        mockMvc.perform(post(SOLICITUD).contentType(MediaType.APPLICATION_JSON).content("""
                        {"nombre":""}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("La solicitud contiene datos inválidos."))
                .andExpect(jsonPath("$.errors.nombre", containsInAnyOrder(NOMBRE_OBLIGATORIO, NOMBRE_CORTO)));

        mockMvc.perform(get(CONSULTA).param("pagina", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(PARAMETROS_INVALIDOS))
                .andExpect(jsonPath("$.errors.pagina[0]").value(PAGINA_INVALIDA));
    }

    @Test
    @DisplayName("Un parámetro omitido y un valor mal formado devuelven sus mensajes correspondientes")
    void parametroOmitidoOConFormatoInvalido_devuelve400ConElMensajeCorrespondiente() throws Exception {
        mockMvc.perform(get(CONSULTA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(PARAMETROS_INVALIDOS))
                .andExpect(jsonPath("$.errors.pagina[0]").value("El parámetro es obligatorio."));

        mockMvc.perform(get(CONSULTA).param("pagina", "texto"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El parámetro 'pagina' tiene un formato inválido."))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    @DisplayName("Un JSON ilegible devuelve HTTP 400 con un mensaje genérico")
    void cuerpoIlegible_devuelve400ConUnMensajeGenerico() throws Exception {
        mockMvc.perform(post(SOLICITUD).contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El cuerpo de la solicitud no tiene un formato válido."))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    @DisplayName("Un método no admitido devuelve HTTP 405 y los métodos permitidos en Allow")
    void metodoNoAdmitido_devuelve405YConservaLaCabeceraAllow() throws Exception {
        mockMvc.perform(put(SOLICITUD))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string(HttpHeaders.ALLOW, containsString("POST")))
                .andExpect(header().string(HttpHeaders.ALLOW, containsString("PATCH")))
                .andExpect(jsonPath("$.message").value("El método HTTP solicitado no está permitido para este recurso."));
    }

    @Test
    @DisplayName("Un tipo de contenido no admitido devuelve HTTP 415 con las cabeceras Accept y Accept-Patch")
    void tipoDeContenidoNoAdmitido_devuelve415YConservaLasCabecerasDeSpring() throws Exception {
        mockMvc.perform(patch(SOLICITUD).contentType(MediaType.TEXT_PLAIN).content("texto"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(header().string(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE))
                .andExpect(header().string(HttpHeaders.ACCEPT_PATCH, MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.message").value("El tipo de contenido de la solicitud no está admitido."));
    }

    @Test
    @DisplayName("Un formato de respuesta incompatible devuelve HTTP 406 y anuncia el formato disponible")
    void formatoDeRespuestaNoDisponible_devuelve406YConservaLasCabecerasDeSpring() throws Exception {
        MvcResult resultado = mockMvc.perform(get(CONSULTA).param("pagina", "0").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isNotAcceptable())
                .andExpect(header().string(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE))
                .andReturn();

        assertThat(resultado.getResolvedException()).isInstanceOf(HttpMediaTypeNotAcceptableException.class);
        HttpMediaTypeNotAcceptableException excepcion = (HttpMediaTypeNotAcceptableException) resultado.getResolvedException();
        ResponseEntity<ApiErrorResponse> respuesta = manejador.handleHttpMediaTypeNotAcceptableException(excepcion);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.NOT_ACCEPTABLE);
        assertThat(respuesta.getHeaders().getAccept()).containsExactly(MediaType.APPLICATION_JSON);
        assertThat(respuesta.getBody()).isNotNull().satisfies(cuerpo -> {
            assertThat(cuerpo.message()).isEqualTo(FORMATO_NO_DISPONIBLE);
            assertThat(cuerpo.errors()).isEmpty();
        });
    }

    @Test
    @DisplayName("Una excepción no prevista devuelve HTTP 500 con un mensaje genérico")
    void excepcionNoPrevista_devuelve500SinExponerElDetalleInterno() throws Exception {
        mockMvc.perform(get(ERROR))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Error interno del servidor."))
                .andExpect(jsonPath("$.errors").isEmpty())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(content().string(not(containsString(DETALLE_INTERNO))));
    }

    @RestController
    static class ControladorDePrueba {

        @RequestMapping(path = SOLICITUD, method = {RequestMethod.POST, RequestMethod.PATCH},
                consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
        public Solicitud recibir(@Valid @RequestBody Solicitud solicitud) {
            return solicitud;
        }

        @GetMapping(path = CONSULTA, produces = MediaType.APPLICATION_JSON_VALUE)
        public Map<String, Integer> consultar(@RequestParam @Min(value = 0, message = PAGINA_INVALIDA) int pagina) {
            return Map.of("pagina", pagina);
        }

        @GetMapping(ERROR)
        public void fallar() {
            throw new IllegalStateException(DETALLE_INTERNO);
        }
    }

    record Solicitud(
            @NotBlank(message = NOMBRE_OBLIGATORIO)
            @Size(min = 3, message = NOMBRE_CORTO)
            String nombre
    ) {
    }
}
