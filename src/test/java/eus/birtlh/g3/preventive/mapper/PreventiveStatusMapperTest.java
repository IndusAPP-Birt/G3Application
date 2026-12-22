package eus.birtlh.g3.preventive.mapper;

import eus.birtlh.g3.preventive.PreventiveStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PreventiveStatusMapperTest {

    @ParameterizedTest
    @CsvSource({"PENDING,Pendiente de asignación", "ASSIGNED,Asignado", "IN_PROGRESS,En progreso",
            "COMPLETED,Completado"})
    @DisplayName("Cada estado de preventivo se convierte en su código y descripción")
    void convertirEstado_devuelveElCodigoYLaDescripcionDelCatalogo(PreventiveStatus estado, String descripcion) {
        var respuesta = PreventiveStatusMapper.toResponse(estado);
        assertThat(respuesta.code()).isEqualTo(estado.name());
        assertThat(respuesta.description()).isEqualTo(descripcion);
    }

    @Test
    @DisplayName("La conversión rechaza un estado de preventivo nulo")
    void convertirEstado_rechazaUnEstadoNulo() {
        assertThatThrownBy(() -> PreventiveStatusMapper.toResponse(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El estado del preventivo es obligatorio.");
    }
}
