package com.studyflow.studyflow.models;

import com.studyflow.studyflow.enums.StudySessionStatus;
import com.studyflow.studyflow.model.StudySessionRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.time.Instant;

public class StudySessionRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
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
    @DisplayName("Rejeita quando finishedAt é anterior a startedAt")
    void shouldRejectWhenFinishedBeforeStarted() {
        StudySessionRequest request = validRequest();
        request.setFinishedAt(Instant.parse("2026-01-01T09:00:00Z"));

        assertThat(validator.validate(request))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("timeValid");
    }
}
