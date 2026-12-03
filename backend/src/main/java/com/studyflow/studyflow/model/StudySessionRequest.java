package com.studyflow.studyflow.model;

import com.studyflow.studyflow.enums.StudySessionStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudySessionRequest {

    @NotNull
    private String subject;

    @NotNull
    private String topic;

    @NotNull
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
}
