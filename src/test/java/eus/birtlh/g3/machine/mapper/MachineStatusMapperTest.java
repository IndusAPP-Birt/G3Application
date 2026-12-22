package eus.birtlh.g3.machine.mapper;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.machine.MachineStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MachineStatusMapperTest {

    @ParameterizedTest(name = "{0}")
    @CsvSource({"ACTIVE, Activa", "INACTIVE, Inactiva", "RETIRED, Retirada"})
    @DisplayName("Cada estado operativo se convierte en su código y descripción")
    void convertirEstado_devuelveElCodigoYLaDescripcionDeCadaEstadoOperativo(MachineStatus estado, String descripcion) {
        assertThat(MachineStatusMapper.toResponse(estado))
                .isEqualTo(new CatalogOptionResponse(estado.name(), descripcion));
    }

    @Test
    @DisplayName("La conversión rechaza un estado operativo nulo")
    void convertirEstado_rechazaUnEstadoNulo() {
        assertThatThrownBy(() -> MachineStatusMapper.toResponse(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El estado operativo es obligatorio.");
    }
}
