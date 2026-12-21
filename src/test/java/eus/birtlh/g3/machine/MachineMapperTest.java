package eus.birtlh.g3.machine;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.machine.dto.MachineResponse;
import eus.birtlh.g3.machine.mapper.MachineMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class MachineMapperTest {

    private static final LocalDate FECHA_SERVICIO = LocalDate.of(2020, 1, 1);
    private static final Instant ALTA = Instant.parse("2021-01-02T10:00:00Z");
    private static final Instant ACTUALIZACION = Instant.parse("2021-01-03T10:00:00Z");

    @Test
    @DisplayName("La respuesta contiene los datos de la máquina y la opción de catálogo del estado")
    void convertirMaquina_devuelveSusDatosYElEstadoComoOpcionDeCatalogo() {
        Machine maquina = new Machine(
                "MAQ-BOMBA-01", "Bomba", "Fagor", "B-01", "SN-BOMBA-01", "Nave 1", FECHA_SERVICIO
        );
        maquina.changeStatus(MachineStatus.INACTIVE);
        asignarId(maquina);
        ReflectionTestUtils.setField(maquina, "createdAt", ALTA);
        ReflectionTestUtils.setField(maquina, "updatedAt", ACTUALIZACION);

        assertThat(MachineMapper.toResponse(maquina)).isEqualTo(new MachineResponse(
                1L, "MAQ-BOMBA-01", "Bomba", "Fagor", "B-01", "SN-BOMBA-01", "Nave 1", FECHA_SERVICIO,
                new CatalogOptionResponse("INACTIVE", "Inactiva"), ALTA, ACTUALIZACION
        ));
    }

    @Test
    @DisplayName("La respuesta conserva los campos opcionales nulos")
    void convertirMaquina_conservaLosCamposOpcionalesNulos() {
        Machine maquina = maquinaSinDatosOpcionales();
        asignarId(maquina);

        MachineResponse respuesta = MachineMapper.toResponse(maquina);

        assertThat(respuesta.manufacturer()).isNull();
        assertThat(respuesta.model()).isNull();
        assertThat(respuesta.serialNumber()).isNull();
        assertThat(respuesta.location()).isNull();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("maquinasInvalidas")
    @DisplayName("La conversión rechaza una máquina nula, sin ID o sin estado operativo")
    void convertirMaquina_rechazaUnaMaquinaNulaSinIdOSinEstadoOperativo(
            String caso, Machine maquina, String mensaje
    ) {
        assertThatThrownBy(() -> MachineMapper.toResponse(maquina))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(mensaje);
    }

    private static Stream<Arguments> maquinasInvalidas() {
        Machine sinEstado = maquinaSinDatosOpcionales();
        asignarId(sinEstado);
        sinEstado.changeStatus(null);
        return Stream.of(
                arguments("Máquina nula", null, "La máquina es obligatoria."),
                arguments("Máquina sin ID", maquinaSinDatosOpcionales(), "La máquina debe tener un ID."),
                arguments("Máquina sin estado", sinEstado, "El estado operativo es obligatorio.")
        );
    }

    private static Machine maquinaSinDatosOpcionales() {
        return new Machine("MAQ-BOMBA-01", "Bomba", null, null, null, null, FECHA_SERVICIO);
    }

    private static void asignarId(Machine maquina) {
        ReflectionTestUtils.setField(maquina, "id", 1L);
    }
}
