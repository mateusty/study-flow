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

    @NotBlank(message = "Assunto é obrigatório")
    private String subject;

    @NotBlank(message = "Tópico é obrigatório")
    private String topic;

    @NotBlank(message = "Atividade é obrigatória")
    private String activity;

    @NotNull(message = "O tempo de início é obrigatório")
    private Instant startedAt;

    private Instant finishedAt;

    @NotNull(message = "O status é obrigatório")
    private StudySessionStatus status;

    private String notes;

    @AssertTrue(message = "startedAt deve ser anterior a finishedAt")
    public boolean isTimeValid() {
        if(finishedAt == null || startedAt == null) {
            return true;
        }
        return startedAt.isBefore(finishedAt);
    }

    @AssertTrue(message = "finishedAt não pode ser nulo se a sessão foi completa")
    public boolean isFinishedAtNotNullWhenStatusIsCompleted() {
        return status != StudySessionStatus.COMPLETED || finishedAt != null;
    }
}
