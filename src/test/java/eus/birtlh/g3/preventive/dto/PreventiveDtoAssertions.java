package eus.birtlh.g3.preventive.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

final class PreventiveDtoAssertions {

    static final LocalDate VENCIMIENTO = LocalDate.of(2026, 2, 1);

    private PreventiveDtoAssertions() {
    }

    static void sinErrores(Object solicitud) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(solicitud)).isEmpty();
        }
    }

    static <T> void error(T solicitud, String campo, String mensaje) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(solicitud))
                    .filteredOn(violacion -> violacion.getPropertyPath().toString().equals(campo))
                    .extracting(ConstraintViolation::getMessage)
                    .contains(mensaje);
        }
    }
}
