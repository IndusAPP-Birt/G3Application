package eus.birtlh.g3.preventive;

import eus.birtlh.g3.common.FunctionalCodeGenerator;
import eus.birtlh.g3.machine.MachineStatus;
import eus.birtlh.g3.preventive.repository.PreventivePlanAssignmentRepository;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.stream.IntStream;

import static eus.birtlh.g3.preventive.PreventiveTestData.VENCIMIENTO;
import static eus.birtlh.g3.preventive.PreventiveTestData.asignacion;
import static eus.birtlh.g3.preventive.PreventiveTestData.maquina;
import static eus.birtlh.g3.preventive.PreventiveTestData.plan;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class PreventiveGenerationServiceTest {

    private final PreventivePlanAssignmentRepository asignaciones = mock(PreventivePlanAssignmentRepository.class);
    private final PreventiveRepository preventivos = mock(PreventiveRepository.class);
    private final FunctionalCodeGenerator generador = mock(FunctionalCodeGenerator.class);
    private final PreventiveGenerationService servicio = new PreventiveGenerationService(asignaciones, preventivos, generador);

    @Test
    @DisplayName("La generación guarda un preventivo pendiente y avanza su vencimiento")
    void generarPreventivos_creaUnoPendientePorAsignacionElegibleYAvanzaElVencimiento() {
        var asignacion = asignacion();
        prepararLote(asignacion);
        when(preventivos.save(any(Preventive.class))).thenAnswer(llamada -> {
            assertThat(asignacion.getNextDueDate()).isEqualTo(VENCIMIENTO);
            return llamada.getArgument(0);
        });

        assertThat(servicio.generatePendingPreventives(VENCIMIENTO.plusDays(61))).isEqualTo(1);

        var captor = ArgumentCaptor.forClass(Preventive.class);
        verify(preventivos).save(captor.capture());
        var generado = captor.getValue();
        assertThat(generado.getStatus()).isEqualTo(PreventiveStatus.PENDING);
        assertThat(generado.getPreventiveCode()).isEqualTo("PRV0000001");
        assertThat(generado.getDueDate()).isEqualTo(VENCIMIENTO);
        assertThat(generado.getPreventivePlanAssignment()).isSameAs(asignacion);
        assertThat(asignacion.getNextDueDate()).isEqualTo(VENCIMIENTO.plusDays(30));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("La generación empieza el primer día elegible")
    void generarPreventivos_admiteLaPrimeraFechaElegibleYOmiteElDiaAnterior(boolean primerDia) {
        var asignacion = asignacion();
        prepararLote(asignacion);

        assertThat(servicio.generatePendingPreventives(asignacion.firstEligibleGenerationDate()
                .minusDays(primerDia ? 0 : 1))).isEqualTo(primerDia ? 1 : 0);

        verify(preventivos, times(primerDia ? 1 : 0)).save(any(Preventive.class));
        assertThat(asignacion.getNextDueDate()).isEqualTo(VENCIMIENTO.plusDays(primerDia ? 30 : 0));
    }

    @Test
    @DisplayName("La generación omite las asignaciones, los planes y las máquinas inactivos")
    void generarPreventivos_omitePlanesAsignacionesYMaquinasInactivos() {
        var asignacionInactiva = asignacion();
        asignacionInactiva.deactivate();
        var planInactivo = asignacion();
        planInactivo.getPreventivePlan().deactivate();
        var maquinaInactiva = new PreventivePlanAssignment("PPA0000002", plan(),
                maquina(MachineStatus.RETIRED), 30, 5, VENCIMIENTO);
        prepararLote(asignacionInactiva, planInactivo, maquinaInactiva);

        assertThat(servicio.generatePendingPreventives(VENCIMIENTO)).isZero();

        verifyNoInteractions(preventivos);
        assertThat(maquinaInactiva.getNextDueDate()).isEqualTo(VENCIMIENTO);
    }

    @Test
    @DisplayName("La generación recorre todos los lotes y suma los preventivos creados")
    void generarPreventivos_recorreTodosLosLotesYDevuelveElTotalGenerado() {
        var primera = asignacion();
        var segunda = asignacion();
        var loteInicial = lote(0);
        var loteSiguiente = lote(1);
        var asignacionesIniciales = IntStream.range(0, 100)
                .mapToObj(i -> i == 0 ? primera : asignacion())
                .toList();
        asignacionesIniciales.stream().skip(1).forEach(asignacion -> asignacion.scheduleNextDueDate(VENCIMIENTO.plusYears(1)));
        when(asignaciones.findByActive(true, loteInicial)).thenReturn(new PageImpl<>(asignacionesIniciales, loteInicial, 101));
        when(asignaciones.findByActive(true, loteSiguiente)).thenReturn(new PageImpl<>(List.of(segunda), loteSiguiente, 101));
        when(generador.generate(eq("PRV"), any())).thenReturn("PRV0000001", "PRV0000002");

        assertThat(servicio.generatePendingPreventives(VENCIMIENTO)).isEqualTo(2);

        var orden = inOrder(asignaciones);
        orden.verify(asignaciones).findByActive(true, loteInicial);
        orden.verify(asignaciones).findByActive(true, loteSiguiente);
        verifyNoMoreInteractions(asignaciones);
        verify(preventivos, times(2)).save(any(Preventive.class));
    }

    private void prepararLote(PreventivePlanAssignment... elementos) {
        var pagina = lote(0);
        when(asignaciones.findByActive(true, pagina)).thenReturn(new PageImpl<>(List.of(elementos), pagina, elementos.length));
        when(generador.generate(eq("PRV"), any())).thenReturn("PRV0000001");
    }

    private PageRequest lote(int pagina) {
        return PageRequest.of(pagina, 100, Sort.by("id").ascending());
    }
}
