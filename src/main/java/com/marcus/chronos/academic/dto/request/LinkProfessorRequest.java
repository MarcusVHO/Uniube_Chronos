package com.marcus.chronos.academic.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record LinkProfessorRequest(
        @NotNull(message = "é obrigatório")
        @Schema(description = "Id do professor", example = "1")
        Long professorId
) {
}
