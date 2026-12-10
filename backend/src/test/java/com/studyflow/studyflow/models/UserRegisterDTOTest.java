package com.studyflow.studyflow.models;

import com.studyflow.studyflow.model.UserRegisterDTO;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.studyflow.studyflow.support.TestData.validUserRegister;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.stream.Collectors;

public class UserRegisterDTOTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private Set<String> violatedProperties(UserRegisterDTO request) {
        return validator.validate(request)
                .stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    @Test
    @DisplayName("Aceita quando requisição é válida")
    void shouldAcceptWhenRequestIsValid() {
        UserRegisterDTO user = validUserRegister();

        assertThat(violatedProperties(user)).isEmpty();
    }

    @Test
    @DisplayName("Rejeita quando email tem formato inválido")
    void shouldRejectWhenEmailIsMalformed() {
        UserRegisterDTO user = validUserRegister();
        user.setEmail("johndoe");

        assertThat(violatedProperties(user)).contains("email");
    }

    @Test
    @DisplayName("Rejeita quando senha é vazia")
    void shouldRejectWhenPasswordIsBlank() {
        UserRegisterDTO user = validUserRegister();
        user.setPassword("");

        assertThat(violatedProperties(user)).contains("password");
    }
}
