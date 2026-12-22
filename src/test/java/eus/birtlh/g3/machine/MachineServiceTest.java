package eus.birtlh.g3.machine;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.machine.dto.CreateMachineRequest;
import eus.birtlh.g3.machine.dto.MachineResponse;
import eus.birtlh.g3.machine.dto.UpdateAssetCodeRequest;
import eus.birtlh.g3.machine.dto.UpdateMachineRequest;
import eus.birtlh.g3.machine.exception.AssetCodeAlreadyInUseException;
import eus.birtlh.g3.machine.exception.MachineNotFoundException;
import eus.birtlh.g3.machine.exception.SerialNumberAlreadyInUseException;
import eus.birtlh.g3.machine.mapper.MachineMapper;
import eus.birtlh.g3.machine.repository.MachineRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MachineServiceTest {

    private static final PageRequest SOLICITUD = PageRequest.of(1, 2, Sort.by("id").descending());
    private static final LocalDate FECHA_SERVICIO = LocalDate.of(2020, 1, 1);
    private static final UpdateMachineRequest ACTUALIZACION = new UpdateMachineRequest(
            "Bomba auxiliar", "Fagor", "Bomba-20", "SN-BOMBA-02", "Nave 2", MachineStatus.INACTIVE
    );

    @Mock
    private MachineRepository machineRepository;

    private MachineService machineService;
    private Machine maquina;

    @BeforeEach
    void prepararServicio() {
        machineService = new MachineService(machineRepository);
        maquina = conDatosDePersistencia(new Machine(
                "MAQ-BOMBA-01", "Bomba", "Fagor", "Bomba-10", "SN-BOMBA-01", "Nave 1", FECHA_SERVICIO
        ));
    }

    @Test
    @DisplayName("El catálogo contiene los tres estados operativos")
    void obtenerEstadosOperativos_devuelveElCatalogoCompleto() {
        assertThat(machineService.getAllStatuses()).containsExactly(
                new CatalogOptionResponse("ACTIVE", "Activa"),
                new CatalogOptionResponse("INACTIVE", "Inactiva"),
                new CatalogOptionResponse("RETIRED", "Retirada")
        );
    }

    @Test
    @DisplayName("El listado solicita ID descendente y conserva los metadatos de la página")
    void obtenerMaquinas_solicitaUnaPaginaOrdenadaPorIdDescendenteYConservaSusMetadatos() {
        when(machineRepository.findAll(SOLICITUD)).thenReturn(pagina());

        comprobarPagina(machineService.getAllMachines(1, 2));
    }

    @Test
    @DisplayName("La consulta por ID devuelve los datos de la máquina encontrada")
    void obtenerMaquinaPorId_devuelveLosDatosDeLaMaquina() {
        when(machineRepository.findById(1L)).thenReturn(Optional.of(maquina));

        assertThat(machineService.getMachineById(1L)).isEqualTo(MachineMapper.toResponse(maquina));
    }

    @Test
    @DisplayName("La consulta por ID falla si la máquina no existe")
    void obtenerMaquinaPorId_fallaSiLaMaquinaNoExiste() {
        when(machineRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> machineService.getMachineById(99L))
                .isInstanceOf(MachineNotFoundException.class)
                .hasMessage("No existe una máquina con el ID 99.");
    }

    @Test
    @DisplayName("La búsqueda patrimonial solicita las coincidencias por ID descendente")
    void buscarMaquinasPorCodigoPatrimonial_solicitaLasCoincidenciasPorIdDescendente() {
        when(machineRepository.findByAssetCodeContainingIgnoreCase("maq-bomba", SOLICITUD)).thenReturn(pagina());

        comprobarPagina(machineService.getMachinesByAssetCode(1, 2, "maq-bomba"));
    }

    @Test
    @DisplayName("La búsqueda por número de serie solicita las coincidencias por ID descendente")
    void buscarMaquinasPorNumeroDeSerie_solicitaLasCoincidenciasPorIdDescendente() {
        when(machineRepository.findBySerialNumberContainingIgnoreCase("sn-bomba", SOLICITUD)).thenReturn(pagina());

        comprobarPagina(machineService.getMachinesBySerialNumber(1, 2, "sn-bomba"));
    }

    @Test
    @DisplayName("El filtro por estado solicita las máquinas del estado indicado por ID descendente")
    void buscarMaquinasPorEstado_solicitaUnaPaginaDelEstadoIndicadoOrdenadaPorIdDescendente() {
        when(machineRepository.findByStatus(MachineStatus.ACTIVE, SOLICITUD)).thenReturn(pagina());

        comprobarPagina(machineService.getMachinesByStatus(1, 2, MachineStatus.ACTIVE));
    }

    @Test
    @DisplayName("El alta guarda los datos y devuelve la máquina activa")
    void crearMaquina_guardaLosDatosYDevuelveLaMaquinaEnEstadoActivo() {
        CreateMachineRequest alta = solicitudDeAlta("SN-BOMBA-01");
        when(machineRepository.save(any(Machine.class)))
                .thenAnswer(invocacion -> conDatosDePersistencia(invocacion.getArgument(0)));

        MachineResponse creada = machineService.createMachine(alta);

        assertThat(creada).isEqualTo(MachineMapper.toResponse(maquina));
        assertThat(creada.status().code()).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("El alta sin número de serie omite la comprobación de unicidad")
    void crearMaquina_sinNumeroDeSerie_omiteLaComprobacionDeUnicidadDelNumero() {
        when(machineRepository.save(any(Machine.class)))
                .thenAnswer(invocacion -> conDatosDePersistencia(invocacion.getArgument(0)));

        assertThat(machineService.createMachine(solicitudDeAlta(null)).serialNumber()).isNull();
        verify(machineRepository, never()).existsBySerialNumber(any());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("El alta rechaza los datos duplicados sin guardar una máquina")
    void crearMaquina_rechazaUnCodigoPatrimonialONumeroDeSerieEnUsoSinGuardar(boolean codigoEnUso) {
        CreateMachineRequest alta = solicitudDeAlta("SN-BOMBA-01");
        if (codigoEnUso) {
            when(machineRepository.existsByAssetCode(alta.assetCode())).thenReturn(true);
        } else {
            when(machineRepository.existsBySerialNumber(alta.serialNumber())).thenReturn(true);
        }

        assertThatThrownBy(() -> machineService.createMachine(alta)).isInstanceOf(
                codigoEnUso ? AssetCodeAlreadyInUseException.class : SerialNumberAlreadyInUseException.class
        );
        verify(machineRepository, never()).save(any(Machine.class));
    }

    @Test
    @DisplayName("La actualización cambia los datos editables y conserva el código y la fecha de puesta en servicio")
    void actualizarMaquina_modificaLosDatosYElEstadoYConservaElCodigoYLaFechaDePuestaEnServicio() {
        when(machineRepository.findById(1L)).thenReturn(Optional.of(maquina));

        MachineResponse actualizada = machineService.updateMachine(1L, ACTUALIZACION);

        assertThat(actualizada.name()).isEqualTo(ACTUALIZACION.name());
        assertThat(actualizada.manufacturer()).isEqualTo(ACTUALIZACION.manufacturer());
        assertThat(actualizada.model()).isEqualTo(ACTUALIZACION.model());
        assertThat(actualizada.serialNumber()).isEqualTo(ACTUALIZACION.serialNumber());
        assertThat(actualizada.location()).isEqualTo(ACTUALIZACION.location());
        assertThat(actualizada.status().code()).isEqualTo("INACTIVE");
        assertThat(actualizada.assetCode()).isEqualTo("MAQ-BOMBA-01");
        assertThat(actualizada.commissionedAt()).isEqualTo(FECHA_SERVICIO);
        verify(machineRepository).flush();
    }

    @Test
    @DisplayName("La actualización elimina los valores opcionales omitidos")
    void actualizarMaquina_dejaSinValorLosCamposOpcionalesOmitidos() {
        when(machineRepository.findById(1L)).thenReturn(Optional.of(maquina));
        UpdateMachineRequest solicitud = new UpdateMachineRequest("Bomba", null, null, null, null, MachineStatus.ACTIVE);

        MachineResponse actualizada = machineService.updateMachine(1L, solicitud);

        assertThat(actualizada.manufacturer()).isNull();
        assertThat(actualizada.model()).isNull();
        assertThat(actualizada.serialNumber()).isNull();
        assertThat(actualizada.location()).isNull();
        verify(machineRepository, never()).existsBySerialNumberAndIdNot(any(), any());
    }

    @Test
    @DisplayName("La máquina puede conservar su propio número de serie")
    void actualizarMaquina_admiteConservarElNumeroDeSeriePropio() {
        when(machineRepository.findById(1L)).thenReturn(Optional.of(maquina));
        UpdateMachineRequest solicitud = new UpdateMachineRequest(
                "Bomba auxiliar", null, null, "SN-BOMBA-01", null, MachineStatus.ACTIVE
        );

        assertThat(machineService.updateMachine(1L, solicitud).serialNumber()).isEqualTo("SN-BOMBA-01");
        verify(machineRepository).existsBySerialNumberAndIdNot("SN-BOMBA-01", 1L);
    }

    @Test
    @DisplayName("El número de serie de otra máquina impide la actualización")
    void actualizarMaquina_rechazaElNumeroDeSerieDeOtraMaquinaSinModificarLosDatos() {
        MachineResponse anterior = MachineMapper.toResponse(maquina);
        when(machineRepository.findById(1L)).thenReturn(Optional.of(maquina));
        when(machineRepository.existsBySerialNumberAndIdNot("SN-BOMBA-02", 1L)).thenReturn(true);

        assertThatThrownBy(() -> machineService.updateMachine(1L, ACTUALIZACION))
                .isInstanceOf(SerialNumberAlreadyInUseException.class);
        assertThat(MachineMapper.toResponse(maquina)).isEqualTo(anterior);
        verify(machineRepository, never()).flush();
    }

    @ParameterizedTest
    @ValueSource(strings = {"MAQ-BOMBA-01", "MAQ-BOMBA-03"})
    @DisplayName("La corrección del código patrimonial conserva los demás datos")
    void corregirCodigoPatrimonial_admiteUnCodigoLibreOElPropioYConservaLosDemasDatos(String codigo) {
        MachineResponse anterior = MachineMapper.toResponse(maquina);
        when(machineRepository.findById(1L)).thenReturn(Optional.of(maquina));

        MachineResponse corregida = machineService.updateMachineAssetCode(1L, new UpdateAssetCodeRequest(codigo));

        assertThat(corregida.assetCode()).isEqualTo(codigo);
        assertThat(corregida).usingRecursiveComparison().ignoringFields("assetCode").isEqualTo(anterior);
        verify(machineRepository).existsByAssetCodeAndIdNot(codigo, 1L);
        verify(machineRepository).flush();
    }

    @Test
    @DisplayName("El código patrimonial de otra máquina impide la corrección")
    void corregirCodigoPatrimonial_rechazaElCodigoDeOtraMaquinaSinModificarLosDatos() {
        MachineResponse anterior = MachineMapper.toResponse(maquina);
        when(machineRepository.findById(1L)).thenReturn(Optional.of(maquina));
        when(machineRepository.existsByAssetCodeAndIdNot("MAQ-BOMBA-02", 1L)).thenReturn(true);

        assertThatThrownBy(() -> machineService.updateMachineAssetCode(1L, new UpdateAssetCodeRequest("MAQ-BOMBA-02")))
                .isInstanceOf(AssetCodeAlreadyInUseException.class);
        assertThat(MachineMapper.toResponse(maquina)).isEqualTo(anterior);
        verify(machineRepository, never()).flush();
    }

    @Test
    @DisplayName("La actualización y la corrección fallan si la máquina no existe")
    void actualizarMaquinaOCorregirSuCodigo_fallaSiLaMaquinaNoExiste() {
        when(machineRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> machineService.updateMachine(99L, ACTUALIZACION))
                .isInstanceOf(MachineNotFoundException.class);
        assertThatThrownBy(() -> machineService.updateMachineAssetCode(99L, new UpdateAssetCodeRequest("MAQ-99")))
                .isInstanceOf(MachineNotFoundException.class);
        verify(machineRepository, never()).flush();
    }

    private static CreateMachineRequest solicitudDeAlta(String numeroDeSerie) {
        return new CreateMachineRequest("MAQ-BOMBA-01", "Bomba", "Fagor", "Bomba-10", numeroDeSerie, "Nave 1", FECHA_SERVICIO);
    }

    private static Machine conDatosDePersistencia(Machine maquina) {
        ReflectionTestUtils.setField(maquina, "id", 1L);
        ReflectionTestUtils.setField(maquina, "createdAt", Instant.EPOCH);
        ReflectionTestUtils.setField(maquina, "updatedAt", Instant.EPOCH);
        return maquina;
    }

    private Page<Machine> pagina() {
        return new PageImpl<>(List.of(maquina), SOLICITUD, 3);
    }

    private void comprobarPagina(PageResponse<MachineResponse> pagina) {
        assertThat(pagina.content()).containsExactly(MachineMapper.toResponse(maquina));
        assertThat(pagina.page()).isEqualTo(1);
        assertThat(pagina.size()).isEqualTo(2);
        assertThat(pagina.totalElements()).isEqualTo(3);
        assertThat(pagina.totalPages()).isEqualTo(2);
    }
}
