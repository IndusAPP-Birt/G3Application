package eus.birtlh.g3.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class FunctionalCodeGeneratorTest {

    private final FunctionalCodeGenerator generador = new FunctionalCodeGenerator();

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"USR", "PLN", "PPA", "PRV", "INC", "ACT", "REJ"})
    @DisplayName("El código conserva el prefijo y añade siete dígitos")
    void generarCodigo_conservaElPrefijoYAnadeSieteDigitos(String prefijo) {
        List<String> consultados = new ArrayList<>();

        String codigo = generador.generate(prefijo, candidato -> {
            consultados.add(candidato);
            return false;
        });

        assertThat(codigo).matches(prefijo + "[0-9]{7}");
        assertThat(consultados).containsExactly(codigo);
    }

    @Test
    @ResourceLock(Resources.LOCALE)
    @DisplayName("El código usa dígitos ASCII con una configuración regional que emplea otros dígitos")
    void generarCodigo_usaDigitosAsciiConCualquierConfiguracionRegional() {
        Locale anterior = Locale.getDefault(Locale.Category.FORMAT);
        try {
            Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag("ar-EG-u-nu-arab"));

            assertThat(generador.generate("INC", candidato -> false)).matches("INC[0-9]{7}");
        } finally {
            Locale.setDefault(Locale.Category.FORMAT, anterior);
        }
    }

    @Test
    @DisplayName("El generador descarta un código ocupado y devuelve el que el predicado acepta")
    void generarCodigo_reintentaHastaQueLaConsultaConfirmaUnCodigoDisponible() {
        List<String> consultados = new ArrayList<>();

        String codigo = generador.generate("ACT", candidato -> {
            consultados.add(candidato);
            return candidato.equals(consultados.getFirst());
        });

        assertThat(consultados).hasSizeGreaterThanOrEqualTo(2);
        assertThat(consultados.subList(0, consultados.size() - 1)).containsOnly(consultados.getFirst());
        assertThat(codigo).isEqualTo(consultados.getLast()).isNotEqualTo(consultados.getFirst());
        assertThat(consultados).allSatisfy(candidato -> assertThat(candidato).matches("ACT[0-9]{7}"));
    }
}
