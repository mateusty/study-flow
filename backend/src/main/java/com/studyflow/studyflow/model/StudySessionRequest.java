package com.studyflow.studyflow.model;

import com.studyflow.studyflow.enums.StudySessionStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudySessionRequest {

    @NotBlank
    private String subject;

    @NotBlank
    private String topic;

    @NotBlank
    private String activity;

    @NotNull
    private Instant startedAt;

    private Instant finishedAt;

    @NotNull
    private StudySessionStatus status;

    private String notes;

    @AssertTrue(message = "startedAt deve ser anterior à finishedAt")
    public boolean isTimeValid() {
        if(finishedAt == null) {
            return true;
        }
        return startedAt.isBefore(finishedAt);
    }

    @AssertTrue(message = "finishedAt não pode ser nulo se a sessão foi completa")
    public boolean isFinishedAtNotNullWhenStatusIsCompleted() {
        return status != StudySessionStatus.COMPLETED || finishedAt != null;
    }
}
