package eus.birtlh.g3.incident.mapper;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.incident.IncidentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IncidentStatusMapperTest {

    @ParameterizedTest(name = "{0}")
    @CsvSource({"OPEN, Abierta", "ASSIGNED, Asignada", "IN_PROGRESS, En progreso", "RESOLVED, Resuelta", "CLOSED, Cerrada"})
    @DisplayName("Cada estado se convierte en su código y descripción")
    void convertirEstado_devuelveElCodigoYLaDescripcionDeCadaEstado(IncidentStatus estado, String descripcion) {
        assertThat(IncidentStatusMapper.toResponse(estado))
                .isEqualTo(new CatalogOptionResponse(estado.name(), descripcion));
    }

    @Test
    @DisplayName("La conversión rechaza un estado nulo")
    void convertirEstado_rechazaUnEstadoNulo() {
        assertThatThrownBy(() -> IncidentStatusMapper.toResponse(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El estado de la incidencia es obligatorio.");
    }
}
