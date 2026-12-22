package eus.birtlh.g3.preventive;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class PreventiveGenerationSchedulerTest {

    @Test
    @DisplayName("El programador llama una vez al servicio de generación")
    void ejecutarTareaProgramada_delegaUnaVezEnElServicioDeGeneracion() {
        var servicio = mock(PreventiveGenerationService.class);
        when(servicio.generatePendingPreventives()).thenReturn(2);

        new PreventiveGenerationScheduler(servicio).generatePendingPreventives();

        verify(servicio).generatePendingPreventives();
        verifyNoMoreInteractions(servicio);
    }
}
