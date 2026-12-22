package eus.birtlh.g3.machine.controller;

import eus.birtlh.g3.auth.config.JwtRolesConverter;
import eus.birtlh.g3.auth.security.RestAccessDeniedHandler;
import eus.birtlh.g3.auth.security.RestAuthenticationEntryPoint;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.config.SecurityConfig;
import eus.birtlh.g3.machine.MachineService;
import eus.birtlh.g3.machine.MachineStatus;
import eus.birtlh.g3.machine.dto.CreateMachineRequest;
import eus.birtlh.g3.machine.dto.MachineResponse;
import eus.birtlh.g3.machine.dto.UpdateAssetCodeRequest;
import eus.birtlh.g3.machine.dto.UpdateMachineRequest;
import eus.birtlh.g3.machine.exception.AssetCodeAlreadyInUseException;
import eus.birtlh.g3.machine.exception.MachineNotFoundException;
import eus.birtlh.g3.machine.exception.SerialNumberAlreadyInUseException;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.UserSecurityDetailsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@WebMvcTest(MachineController.class)
@Import({SecurityConfig.class, JwtRolesConverter.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class})
class MachineControllerTest {

    private static final String MACHINES = "/api/machines";
    private static final String BY_ASSET_CODE = MACHINES + "/by-asset-code";
    private static final String BY_SERIAL_NUMBER = MACHINES + "/by-serial-number";
    private static final String BY_STATUS = MACHINES + "/by-status";
    private static final String PARAMETROS_INVALIDOS = "La solicitud contiene parámetros inválidos.";
    private static final String NO_EXISTE = "No existe una máquina con el ID 99.";
    private static final String CODIGO_EN_USO = "El código patrimonial MAQ-BOMBA-02 ya está en uso.";
    private static final String SERIE_EN_USO = "El número de serie SN-BOMBA-02 ya está en uso.";
    private static final LocalDate FECHA_SERVICIO = LocalDate.of(2020, 1, 1);
    private static final List<CatalogOptionResponse> ESTADOS = List.of(
            new CatalogOptionResponse("ACTIVE", "Activa"),
            new CatalogOptionResponse("INACTIVE", "Inactiva"),
            new CatalogOptionResponse("RETIRED", "Retirada")
    );
    private static final MachineResponse MAQUINA = new MachineResponse(
            1L, "MAQ-BOMBA-01", "Bomba", null, null, "SN-BOMBA-01", null,
            FECHA_SERVICIO, ESTADOS.getFirst(), Instant.EPOCH, Instant.EPOCH
    );
    private static final CreateMachineRequest ALTA = new CreateMachineRequest(
            "MAQ-BOMBA-01", "Bomba", null, null, "SN-BOMBA-01", null, FECHA_SERVICIO
    );
    private static final UpdateMachineRequest ACTUALIZACION = new UpdateMachineRequest(
            "Bomba auxiliar", null, null, "SN-BOMBA-02", null, MachineStatus.INACTIVE
    );
    private static final UpdateAssetCodeRequest CORRECCION = new UpdateAssetCodeRequest("MAQ-BOMBA-02");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MachineService machineService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private UserSecurityDetailsService userSecurityDetailsService;

    @Test
    @DisplayName("El catálogo devuelve los códigos y las descripciones de los estados")
    void listarEstadosOperativos_devuelveLosCodigosYDescripciones() throws Exception {
        when(machineService.getAllStatuses()).thenReturn(ESTADOS);

        mockMvc.perform(como(get(MACHINES + "/statuses"), ROLE_INSPECTOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0].code").value("ACTIVE"))
                .andExpect(jsonPath("$.data[0].description").value("Activa"))
                .andExpect(jsonPath("$.data[1].code").value("INACTIVE"))
                .andExpect(jsonPath("$.data[1].description").value("Inactiva"))
                .andExpect(jsonPath("$.data[2].code").value("RETIRED"))
                .andExpect(jsonPath("$.data[2].description").value("Retirada"));
    }

    @Test
    @DisplayName("El listado usa la primera página y el tamaño predeterminado")
    void listarMaquinas_usaLaPaginacionPredeterminada() throws Exception {
        when(machineService.getAllMachines(0, 20)).thenReturn(new PageResponse<>(List.of(MAQUINA), 0, 20, 1, 1));

        mockMvc.perform(como(get(MACHINES), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(20));
    }

    @Test
    @DisplayName("El detalle devuelve los datos de la máquina solicitada")
    void consultarMaquinaPorId_devuelveLaMaquinaSolicitada() throws Exception {
        when(machineService.getMachineById(1L)).thenReturn(MAQUINA);

        mockMvc.perform(como(get(MACHINES + "/1"), ROLE_INSPECTOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.assetCode").value("MAQ-BOMBA-01"))
                .andExpect(jsonPath("$.data.status.code").value("ACTIVE"));
    }

    @ParameterizedTest(name = "ID {0}")
    @ValueSource(strings = {"0", "-1", "texto"})
    @DisplayName("El detalle, la actualización y la corrección exigen un ID entero positivo")
    void rutasPorId_rechazanUnIdQueNoSeaUnEnteroPositivo(String id) throws Exception {
        mockMvc.perform(como(get(MACHINES + "/{id}", id), ROLE_ADMINISTRATOR))
                .andExpect(status().isBadRequest());
        mockMvc.perform(como(conCuerpo(put(MACHINES + "/{id}", id), ACTUALIZACION), ROLE_ADMINISTRATOR))
                .andExpect(status().isBadRequest());
        mockMvc.perform(como(conCuerpo(put(MACHINES + "/{id}/asset-code", id), CORRECCION), ROLE_ADMINISTRATOR))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(machineService);
    }

    @Test
    @DisplayName("El administrador puede buscar por código patrimonial con espacios en los extremos")
    void buscarMaquinasPorCodigoPatrimonial_recortaElTextoYDevuelveLaPaginaSolicitada() throws Exception {
        when(machineService.getMachinesByAssetCode(1, 1, "maq-bomba"))
                .thenReturn(new PageResponse<>(List.of(MAQUINA), 1, 1, 2, 2));

        mockMvc.perform(como(get(BY_ASSET_CODE).param("assetCode", " maq-bomba ")
                .param("page", "1").param("size", "1"), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Máquinas obtenidas correctamente."))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.content[0].assetCode").value("MAQ-BOMBA-01"));
    }

    @Test
    @DisplayName("La búsqueda por número de serie recorta los espacios y puede devolver una página vacía")
    void buscarMaquinasPorNumeroDeSerie_recortaElTextoYAdmiteUnaPaginaVacia() throws Exception {
        when(machineService.getMachinesBySerialNumber(0, 20, "sn-otro"))
                .thenReturn(new PageResponse<>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(como(get(BY_SERIAL_NUMBER).param("serialNumber", " sn-otro "), ROLE_INSPECTOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isEmpty())
                .andExpect(jsonPath("$.data.totalElements").value(0));
    }

    @ParameterizedTest(name = "{0}, size={1}")
    @MethodSource("tamanosLimitePorRuta")
    @DisplayName("Las consultas paginadas admiten los tamaños 1 y 100")
    void rutasPaginadas_admitenLosTamanosLimiteDePagina(RutaPaginada ruta, int size) throws Exception {
        when(ruta.consulta().buscar(machineService, 0, size))
                .thenReturn(new PageResponse<>(List.of(MAQUINA), 0, size, 1, 1));

        mockMvc.perform(como(ruta.peticion().param("size", String.valueOf(size)), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(size));
    }

    @ParameterizedTest(name = "{0}, {1}={2}")
    @MethodSource("paginacionesInvalidasPorRuta")
    @DisplayName("Las consultas paginadas rechazan números fuera de rango y texto")
    void rutasPaginadas_rechazanLosParametrosDePaginacionInvalidos(RutaPaginada ruta, String campo, String valor)
            throws Exception {
        ResultActions resultado = mockMvc.perform(como(ruta.peticion().param(campo, valor), ROLE_ADMINISTRATOR))
                .andExpect(status().isBadRequest());
        if (valor.equals("texto")) {
            resultado.andExpect(jsonPath("$.message").value("El parámetro '" + campo + "' tiene un formato inválido."));
        } else {
            resultado.andExpect(jsonPath("$.message").value(PARAMETROS_INVALIDOS))
                    .andExpect(jsonPath("$.errors." + campo).isArray());
        }
        verifyNoInteractions(machineService);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rutasPaginadas")
    @DisplayName("Una página fuera del total devuelve 200 con contenido vacío y los totales de la consulta")
    void rutasPaginadas_devuelvenUnaPaginaVaciaCuandoNoHayResultados(RutaPaginada ruta) throws Exception {
        when(ruta.consulta().buscar(machineService, 5, 20))
                .thenReturn(new PageResponse<>(List.of(), 5, 20, 2, 1));

        mockMvc.perform(como(ruta.peticion().param("page", "5"), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isEmpty())
                .andExpect(jsonPath("$.data.page").value(5))
                .andExpect(jsonPath("$.data.size").value(20))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(1));
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("textosDeBusquedaInvalidos")
    @DisplayName("Las búsquedas rechazan el texto ausente, en blanco o fuera de rango")
    void buscarMaquinasPorCodigoONumeroDeSerie_rechazaElTextoAusenteEnBlancoOFueraDeRango(
            String ruta, String campo, String valor
    ) throws Exception {
        MockHttpServletRequestBuilder peticion = get(ruta);
        if (valor != null) {
            peticion.param(campo, valor);
        }

        mockMvc.perform(como(peticion, ROLE_ADMINISTRATOR))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + campo).isArray());
        verifyNoInteractions(machineService);
    }

    @Test
    @DisplayName("La búsqueda patrimonial exige autenticación")
    void buscarMaquinasPorCodigoPatrimonial_sinTokenDevuelveNoAutorizado() throws Exception {
        mockMvc.perform(get(BY_ASSET_CODE).param("assetCode", "maq"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(machineService);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = Role.class, names = {"ROLE_INSPECTOR", "ROLE_MAINTENANCE_TECHNICIAN"})
    @DisplayName("Inspector y técnico no pueden buscar por código patrimonial")
    void buscarMaquinasPorCodigoPatrimonial_comoInspectorOTecnicoDevuelveAccesoDenegado(Role rol) throws Exception {
        mockMvc.perform(como(get(BY_ASSET_CODE).param("assetCode", "maq"), rol))
                .andExpect(status().isForbidden());
        verifyNoInteractions(machineService);
    }

    @Test
    @DisplayName("El filtro devuelve la página de máquinas en el estado operativo solicitado")
    void filtrarMaquinasPorEstado_devuelveLasMaquinasDelEstadoSolicitado() throws Exception {
        when(machineService.getMachinesByStatus(0, 20, MachineStatus.ACTIVE))
                .thenReturn(new PageResponse<>(List.of(MAQUINA), 0, 20, 1, 1));

        mockMvc.perform(como(get(BY_STATUS).param("status", "ACTIVE"), ROLE_INSPECTOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Máquinas obtenidas correctamente."))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].status.code").value("ACTIVE"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "DESCONOCIDO")
    @DisplayName("El filtro por estado rechaza un estado omitido o desconocido")
    void filtrarMaquinasPorEstado_rechazaUnEstadoAusenteODesconocido(String estado) throws Exception {
        MockHttpServletRequestBuilder peticion = get(BY_STATUS);
        if (estado != null) {
            peticion.param("status", estado);
        }

        ResultActions resultado = mockMvc.perform(como(peticion, ROLE_ADMINISTRATOR))
                .andExpect(status().isBadRequest());
        if (estado == null) {
            resultado.andExpect(jsonPath("$.message").value(PARAMETROS_INVALIDOS))
                    .andExpect(jsonPath("$.errors.status[0]").value("El parámetro es obligatorio."));
        } else {
            resultado.andExpect(jsonPath("$.message").value("El parámetro 'status' tiene un formato inválido."));
        }
        verifyNoInteractions(machineService);
    }

    @Test
    @DisplayName("El alta devuelve la máquina creada y su ubicación")
    void crearMaquina_devuelveLosDatosDeLaMaquinaCreadaYSuUbicacion() throws Exception {
        when(machineService.createMachine(ALTA)).thenReturn(MAQUINA);

        mockMvc.perform(como(conCuerpo(post(MACHINES), ALTA), ROLE_ADMINISTRATOR))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/api/machines/1"))
                .andExpect(jsonPath("$.message").value("Máquina creada correctamente."))
                .andExpect(jsonPath("$.data.assetCode").value("MAQ-BOMBA-01"))
                .andExpect(jsonPath("$.data.status.code").value("ACTIVE"));
    }

    @Test
    @DisplayName("La actualización devuelve el estado operativo y los datos editados")
    void actualizarMaquina_devuelveLaMaquinaActualizada() throws Exception {
        MachineResponse actualizada = new MachineResponse(
                1L, MAQUINA.assetCode(), ACTUALIZACION.name(), null, null, ACTUALIZACION.serialNumber(), null,
                FECHA_SERVICIO, ESTADOS.get(1), Instant.EPOCH, Instant.EPOCH
        );
        when(machineService.updateMachine(1L, ACTUALIZACION)).thenReturn(actualizada);

        mockMvc.perform(como(conCuerpo(put(MACHINES + "/1"), ACTUALIZACION), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Máquina actualizada correctamente."))
                .andExpect(jsonPath("$.data.name").value("Bomba auxiliar"))
                .andExpect(jsonPath("$.data.status.code").value("INACTIVE"));
    }

    @Test
    @DisplayName("La corrección devuelve el código patrimonial actualizado")
    void corregirCodigoPatrimonial_devuelveLaMaquinaConElCodigoActualizado() throws Exception {
        MachineResponse corregida = new MachineResponse(
                1L, CORRECCION.assetCode(), MAQUINA.name(), null, null, MAQUINA.serialNumber(), null,
                FECHA_SERVICIO, ESTADOS.getFirst(), Instant.EPOCH, Instant.EPOCH
        );
        when(machineService.updateMachineAssetCode(1L, CORRECCION)).thenReturn(corregida);

        mockMvc.perform(como(conCuerpo(put(MACHINES + "/1/asset-code"), CORRECCION), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Código patrimonial de la máquina actualizado correctamente."))
                .andExpect(jsonPath("$.data.assetCode").value("MAQ-BOMBA-02"))
                .andExpect(jsonPath("$.data.serialNumber").value("SN-BOMBA-01"));
    }

    @ParameterizedTest(name = "{0}, rol={1}")
    @MethodSource("casosDePermisosDeLectura")
    @DisplayName("Las consultas de inventario requieren JWT y admiten los tres roles")
    void consultasDeMaquinas_aplicanLosPermisosDeCadaRol(String url, Role rol, Consumer<MachineService> preparar)
            throws Exception {
        MockHttpServletRequestBuilder peticion = get(URI.create(url));
        if (rol == null) {
            mockMvc.perform(peticion)
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("No se ha proporcionado un token de acceso válido."));
            verifyNoInteractions(machineService);
        } else {
            preparar.accept(machineService);
            mockMvc.perform(como(peticion, rol)).andExpect(status().isOk());
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("escriturasDeMaquinas")
    @DisplayName("Las escrituras exigen autenticación y rol de administrador")
    void escriturasDeMaquinas_rechazanLasSolicitudesSinTokenODeOtrosRoles(
            String ruta, Supplier<MockHttpServletRequestBuilder> peticion, Object cuerpo
    ) throws Exception {
        mockMvc.perform(conCuerpo(peticion.get(), cuerpo)).andExpect(status().isUnauthorized());
        mockMvc.perform(como(conCuerpo(peticion.get(), cuerpo), ROLE_INSPECTOR)).andExpect(status().isForbidden());
        mockMvc.perform(como(conCuerpo(peticion.get(), cuerpo), Role.ROLE_MAINTENANCE_TECHNICIAN))
                .andExpect(status().isForbidden());
        verifyNoInteractions(machineService);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosDeError")
    @DisplayName("La API devuelve el estado y el cuerpo de error esperados")
    void rutasDeMaquinas_devuelvenElEstadoYElCuerpoDeErrorEsperados(
            String caso, MockHttpServletRequestBuilder peticion, Consumer<MachineService> preparar,
            int estado, String mensaje, String campo
    ) throws Exception {
        preparar.accept(machineService);
        ResultActions resultado = mockMvc.perform(como(peticion, ROLE_ADMINISTRATOR))
                .andExpect(status().is(estado))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value(mensaje))
                .andExpect(jsonPath("$.timestamp").exists());
        if (campo != null) {
            resultado.andExpect(jsonPath("$.errors." + campo).isArray());
            verifyNoInteractions(machineService);
        }
    }

    @Test
    @DisplayName("Un JWT inválido devuelve HTTP 401")
    void consultarMaquinas_conTokenInvalidoDevuelveNoAutorizado() throws Exception {
        when(jwtDecoder.decode("jwt-invalido")).thenThrow(new BadJwtException("Token de prueba inválido"));

        mockMvc.perform(get(MACHINES).header(HttpHeaders.AUTHORIZATION, "Bearer jwt-invalido"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("No se ha proporcionado un token de acceso válido."));
        verifyNoInteractions(machineService);
    }

    private static Stream<RutaPaginada> rutasPaginadas() {
        return Stream.of(
                new RutaPaginada(MACHINES, MachineService::getAllMachines),
                new RutaPaginada(BY_ASSET_CODE + "?assetCode=maq",
                        (servicio, page, size) -> servicio.getMachinesByAssetCode(page, size, "maq")),
                new RutaPaginada(BY_SERIAL_NUMBER + "?serialNumber=sn",
                        (servicio, page, size) -> servicio.getMachinesBySerialNumber(page, size, "sn")),
                new RutaPaginada(BY_STATUS + "?status=ACTIVE",
                        (servicio, page, size) -> servicio.getMachinesByStatus(page, size, MachineStatus.ACTIVE))
        );
    }

    private static Stream<Arguments> tamanosLimitePorRuta() {
        return rutasPaginadas().flatMap(ruta -> Stream.of(1, 100).map(size -> arguments(ruta, size)));
    }

    private static Stream<Arguments> paginacionesInvalidasPorRuta() {
        return rutasPaginadas().flatMap(ruta -> Stream.of(
                arguments(ruta, "page", "-1"),
                arguments(ruta, "size", "0"),
                arguments(ruta, "size", "101"),
                arguments(ruta, "page", "texto"),
                arguments(ruta, "size", "texto")
        ));
    }

    private static Stream<Arguments> casosDePermisosDeLectura() {
        Stream<Arguments> paginadas = rutasPaginadas()
                .filter(ruta -> !ruta.url().startsWith(BY_ASSET_CODE))
                .flatMap(ruta -> permisosDeLectura(ruta.url(), servicio -> when(ruta.consulta().buscar(servicio, 0, 20))
                        .thenReturn(new PageResponse<>(List.of(MAQUINA), 0, 20, 1, 1))));
        Stream<Arguments> detalleYCatalogo = Stream.concat(
                permisosDeLectura(MACHINES + "/1", servicio -> when(servicio.getMachineById(1L)).thenReturn(MAQUINA)),
                permisosDeLectura(MACHINES + "/statuses", servicio -> when(servicio.getAllStatuses()).thenReturn(ESTADOS))
        );
        return Stream.concat(paginadas, detalleYCatalogo);
    }

    private static Stream<Arguments> permisosDeLectura(String url, Consumer<MachineService> preparar) {
        return Stream.concat(Stream.of((Role) null), Arrays.stream(Role.values()))
                .map(rol -> arguments(url, rol, preparar));
    }

    private static Stream<Arguments> escriturasDeMaquinas() {
        return Stream.of(
                arguments("Alta", (Supplier<MockHttpServletRequestBuilder>) () -> post(MACHINES), ALTA),
                arguments("Actualización", (Supplier<MockHttpServletRequestBuilder>) () -> put(MACHINES + "/1"), ACTUALIZACION),
                arguments("Corrección", (Supplier<MockHttpServletRequestBuilder>) () -> put(MACHINES + "/1/asset-code"), CORRECCION)
        );
    }

    private static Stream<Arguments> casosDeError() {
        return Stream.of(
                cuerpoInvalido("Alta sin nombre", post(MACHINES), """
                        {"assetCode":"MAQ-BOMBA-01","commissionedAt":"2020-01-01"}
                        """, "name"),
                cuerpoInvalido("Actualización sin estado", put(MACHINES + "/1"), """
                        {"name":"Bomba auxiliar"}
                        """, "request"),
                cuerpoInvalido("Corrección sin código", put(MACHINES + "/1/asset-code"), "{}", "request"),
                errorDeServicio("Detalle de máquina inexistente", get(MACHINES + "/99"), 404, NO_EXISTE,
                        servicio -> when(servicio.getMachineById(99L)).thenThrow(new MachineNotFoundException(NO_EXISTE))),
                errorDeServicio("Actualización de máquina inexistente", json(put(MACHINES + "/99"), """
                        {"name":"Bomba auxiliar","serialNumber":"SN-BOMBA-02","status":"INACTIVE"}
                        """), 404, NO_EXISTE,
                        servicio -> when(servicio.updateMachine(99L, ACTUALIZACION))
                                .thenThrow(new MachineNotFoundException(NO_EXISTE))),
                errorDeServicio("Corrección de máquina inexistente", json(put(MACHINES + "/99/asset-code"), """
                        {"assetCode":"MAQ-BOMBA-02"}
                        """), 404, NO_EXISTE,
                        servicio -> when(servicio.updateMachineAssetCode(99L, CORRECCION))
                                .thenThrow(new MachineNotFoundException(NO_EXISTE))),
                errorDeServicio("Código patrimonial en uso durante el alta", json(post(MACHINES), """
                        {"assetCode":"MAQ-BOMBA-02","name":"Bomba","commissionedAt":"2020-01-01"}
                        """), 409, CODIGO_EN_USO,
                        servicio -> when(servicio.createMachine(new CreateMachineRequest(
                                "MAQ-BOMBA-02", "Bomba", null, null, null, null, FECHA_SERVICIO
                        ))).thenThrow(new AssetCodeAlreadyInUseException(CODIGO_EN_USO))),
                errorDeServicio("Número de serie en uso durante el alta", json(post(MACHINES), """
                        {"assetCode":"MAQ-BOMBA-01","name":"Bomba","serialNumber":"SN-BOMBA-02","commissionedAt":"2020-01-01"}
                        """), 409, SERIE_EN_USO,
                        servicio -> when(servicio.createMachine(new CreateMachineRequest(
                                "MAQ-BOMBA-01", "Bomba", null, null, "SN-BOMBA-02", null, FECHA_SERVICIO
                        ))).thenThrow(new SerialNumberAlreadyInUseException(SERIE_EN_USO))),
                errorDeServicio("Número de serie en uso durante la actualización", json(put(MACHINES + "/1"), """
                        {"name":"Bomba auxiliar","serialNumber":"SN-BOMBA-02","status":"INACTIVE"}
                        """), 409, SERIE_EN_USO,
                        servicio -> when(servicio.updateMachine(1L, ACTUALIZACION))
                                .thenThrow(new SerialNumberAlreadyInUseException(SERIE_EN_USO))),
                errorDeServicio("Código patrimonial en uso durante la corrección", json(put(MACHINES + "/1/asset-code"), """
                        {"assetCode":"MAQ-BOMBA-02"}
                        """), 409, CODIGO_EN_USO,
                        servicio -> when(servicio.updateMachineAssetCode(1L, CORRECCION))
                                .thenThrow(new AssetCodeAlreadyInUseException(CODIGO_EN_USO)))
        );
    }

    private static Arguments cuerpoInvalido(String caso, MockHttpServletRequestBuilder peticion, String cuerpo, String campo) {
        String mensaje = campo.equals("request")
                ? "La solicitud contiene parámetros inválidos."
                : "La solicitud contiene datos inválidos.";
        return arguments(caso, json(peticion, cuerpo), (Consumer<MachineService>) servicio -> {}, 400, mensaje, campo);
    }

    private static Arguments errorDeServicio(
            String caso, MockHttpServletRequestBuilder peticion, int estado, String mensaje, Consumer<MachineService> preparar
    ) {
        return arguments(caso, peticion, preparar, estado, mensaje, null);
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder peticion, String cuerpo) {
        return peticion.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
    }

    private MockHttpServletRequestBuilder conCuerpo(MockHttpServletRequestBuilder peticion, Object cuerpo) {
        return json(peticion, objectMapper.writeValueAsString(cuerpo));
    }

    private static Stream<Arguments> textosDeBusquedaInvalidos() {
        return Stream.concat(
                Stream.of(null, "   ", "a", "a".repeat(51)).map(valor -> arguments(BY_ASSET_CODE, "assetCode", valor)),
                Stream.of(null, "   ", "a", "a".repeat(101)).map(valor -> arguments(BY_SERIAL_NUMBER, "serialNumber", valor))
        );
    }

    private MockHttpServletRequestBuilder como(MockHttpServletRequestBuilder peticion, Role rol) {
        String token = "jwt-" + rol.name();
        when(jwtDecoder.decode(token)).thenReturn(Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .subject("solicitante@example.com")
                .claim("role", rol.name())
                .build());
        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    private record RutaPaginada(String url, ConsultaPaginada consulta) {
        MockHttpServletRequestBuilder peticion() {
            return get(URI.create(url));
        }

        @Override
        public String toString() {
            return url;
        }
    }

    @FunctionalInterface
    private interface ConsultaPaginada {
        PageResponse<MachineResponse> buscar(MachineService servicio, int page, int size);
    }
}
