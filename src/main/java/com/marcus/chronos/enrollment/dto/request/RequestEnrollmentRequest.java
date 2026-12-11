package com.marcus.chronos.enrollment.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record RequestEnrollmentRequest(
        @NotNull(message = "é obrigatória")
        @Schema(description = "Id da turma que o estudante quer acompanhar", example = "1")
        Long schoolClassId
) {
}
