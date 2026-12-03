package com.vethd.backend.DTOs.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class OwnerRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private Set<ConstraintViolation<OwnerRequest>> validar(String telefono) {
        return validator.validate(OwnerRequest.builder().phone(telefono).build());
    }

    @ParameterizedTest
    @ValueSource(strings = {"987654321", "912345678", "900000000"})
    void aceptaCelularPeruanoDe9DigitosQueEmpiezaCon9(String telefono) {
        assertThat(validar(telefono)).isEmpty();
    }

    @Test
    void aceptaTelefonoNuloPorqueSignificaNoCambiarlo() {
        assertThat(validar(null)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "123", "98765432", "9876543210", "887654321", "98765432a", "987 65432", "+51987654321"})
    void rechazaLoQueNoEsCelularPeruanoConMensajeEnEspanol(String telefono) {
        Set<ConstraintViolation<OwnerRequest>> errores = validar(telefono);

        assertThat(errores).hasSize(1);
        assertThat(errores.iterator().next().getMessage())
                .isEqualTo("El teléfono debe ser un celular peruano de 9 dígitos que empiece con 9");
    }
}
