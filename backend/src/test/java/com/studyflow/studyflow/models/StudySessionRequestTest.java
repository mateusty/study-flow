package com.studyflow.studyflow.models;

import com.studyflow.studyflow.enums.StudySessionStatus;
import com.studyflow.studyflow.model.StudySessionRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

public class StudySessionRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private Set<String> violatedProperties(StudySessionRequest request) {
        return validator.validate(request)
                .stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    private StudySessionRequest validRequest() {
        StudySessionRequest request = new StudySessionRequest();
        request.setSubject("Japanese");
        request.setTopic("Hiragana");
        request.setActivity("Reading");
        request.setStartedAt(Instant.parse("2026-01-01T10:00:00Z"));
        request.setFinishedAt(Instant.parse("2026-01-01T11:00:00Z"));
        request.setStatus(StudySessionStatus.COMPLETED);
        return request;
    }

    @Test
    @DisplayName("Aceita quando requisição é válida")
    void shouldAcceptValidRequest() {
        StudySessionRequest request = validRequest();

        assertThat(violatedProperties(request)).isEmpty();
    }

    @Test
    @DisplayName("Rejeita quando finishedAt é igual a startedAt")
    void shouldRejectWhenFinishedTheSameAsStarted() {
        StudySessionRequest request = validRequest();
        request.setFinishedAt(Instant.parse("2026-01-01T09:00:00Z"));
        request.setStartedAt(Instant.parse("2026-01-01T09:00:00Z"));

        assertThat(violatedProperties(request))
                .contains("timeValid");
    }

    @Test
    @DisplayName("Rejeita quando finishedAt é anterior a startedAt")
    void shouldRejectWhenFinishedBeforeStarted() {
        StudySessionRequest request = validRequest();
        request.setFinishedAt(Instant.parse("2026-01-01T09:00:00Z"));

        assertThat(violatedProperties(request))
                .contains("timeValid");
    }

    @Test
    @DisplayName("Rejeita quando startedAt é nulo e finishedAt é presente")
    void shouldRejectWhenStartedAtIsNull() {
        StudySessionRequest request = validRequest();
        request.setStartedAt(null);

        assertThatCode(() -> validator.validate(request)).doesNotThrowAnyException();
        assertThat(violatedProperties(request))
                .contains("startedAt")
                .doesNotContain("timeValid");
    }

    @Test
    @DisplayName("Aceita quando finishedAt é nulo e startedAt é presente")
    void shouldAcceptWhenFinishedIsNull() {
        StudySessionRequest request = validRequest();
        request.setFinishedAt(null);

        assertThat(violatedProperties(request))
                .doesNotContain("timeValid");
    }


    @Test
    @DisplayName("Rejeita quando finishedAt é nulo e status é COMPLETED")
    void shouldRejectWhenFinishedAtIsNullAndStatusIsCompleted() {
        StudySessionRequest request = validRequest();
        request.setFinishedAt(null);

        assertThat(violatedProperties(request))
                .contains("finishedAtNotNullWhenStatusIsCompleted");
    }

    @Test
    @DisplayName("Aceita quando finishedAt é nulo e status é IN_PROGRESS")
    void shouldAcceptWhenFinishedAtIsNullAndStatusIsInProgress() {
        StudySessionRequest request = validRequest();
        request.setStatus(StudySessionStatus.IN_PROGRESS);
        request.setFinishedAt(null);

        assertThat(violatedProperties(request))
                .doesNotContain("finishedAtNotNullWhenStatusIsCompleted");
    }

    @Test
    @DisplayName("Aceita quando finishedAt é nulo e status é CANCELLED")
    void shouldAcceptWhenFinishedAtIsNullAndStatusIsCancelled() {
        StudySessionRequest request = validRequest();
        request.setStatus(StudySessionStatus.CANCELLED);
        request.setFinishedAt(null);

        assertThat(violatedProperties(request))
                .doesNotContain("finishedAtNotNullWhenStatusIsCompleted");
    }

    @Test
    @DisplayName("Rejeita quando status é nulo")
    void shouldRejectWhenStatusIsNull() {
        StudySessionRequest request = validRequest();
        request.setStatus(null);

        assertThatCode(() -> validator.validate(request)).doesNotThrowAnyException();
        assertThat(violatedProperties(request))
                .contains("status")
                .doesNotContain("finishedAtNotNullWhenStatusIsCompleted");
    }
}
