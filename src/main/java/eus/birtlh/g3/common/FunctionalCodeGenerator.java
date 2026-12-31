package eus.birtlh.g3.common;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

/**
 * Genera códigos funcionales con el prefijo del tipo de entidad y siete dígitos del 0 al 9.
 * Usa {@link Locale#ROOT} para conservar ese formato en cualquier configuración regional.
 *
 * <p>La comprobación de disponibilidad no reserva el código. Dos transacciones concurrentes
 * pueden obtener el mismo código antes de guardar. La restricción de unicidad impide el duplicado
 * y el reintento tras una colisión debe gestionarse en la capa de persistencia.</p>
 */
@Component
public class FunctionalCodeGenerator {

    private static final int NUMBER_BOUND = 10_000_000;

    /**
     * Elige un número aleatorio, lo completa con ceros iniciales y le antepone el prefijo.
     * Si el código resultante ya existe, genera otro y repite la comprobación.
     *
     * @param prefix     prefijo del tipo de entidad, por ejemplo {@code ACT}
     * @param codeExists consulta que devuelve {@code true} si el código completo ya está en uso
     * @return código disponible en el momento de la comprobación, por ejemplo {@code ACT0000042}
     */
    public String generate(String prefix, @NonNull Predicate<String> codeExists) {
        String code;

        do {
            int number = ThreadLocalRandom.current().nextInt(NUMBER_BOUND);
            code = String.format(
                    Locale.ROOT,
                    "%s%07d",
                    prefix,
                    number
            );
        } while (codeExists.test(code));

        return code;
    }
}
