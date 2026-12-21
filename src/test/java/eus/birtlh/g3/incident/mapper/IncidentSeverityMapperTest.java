package eus.birtlh.g3.incident.mapper;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.incident.IncidentSeverity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IncidentSeverityMapperTest {

    @ParameterizedTest(name = "{0}")
    @CsvSource({"LOW, Baja", "MEDIUM, Media", "HIGH, Alta", "CRITICAL, Crítica"})
    @DisplayName("Cada gravedad se convierte en su código y descripción")
    void convertirGravedad_devuelveElCodigoYLaDescripcionDeCadaGravedad(IncidentSeverity gravedad, String descripcion) {
        assertThat(IncidentSeverityMapper.toResponse(gravedad))
                .isEqualTo(new CatalogOptionResponse(gravedad.name(), descripcion));
    }

    @Test
    @DisplayName("La conversión rechaza una gravedad nula")
    void convertirGravedad_rechazaUnaGravedadNula() {
        assertThatThrownBy(() -> IncidentSeverityMapper.toResponse(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La gravedad de la incidencia es obligatoria.");
    }
}
