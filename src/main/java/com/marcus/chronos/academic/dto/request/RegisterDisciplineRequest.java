package com.marcus.chronos.academic.dto.request;

import com.marcus.chronos.academic.enums.DisciplineType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterDisciplineRequest(
        @NotNull(message = "é obrigatória")
        @Schema(description = "Id da matéria", example = "1")
        Long subjectId,

        @NotNull(message = "é obrigatório")
        @Schema(description = "Id do campus", example = "1")
        Long campusId,

        @NotNull(message = "é obrigatório")
        @Schema(description = "Teórica ou prática")
        DisciplineType type,

        @NotBlank(message = "é obrigatório")
        @Size(max = 20, message = "deve ter no máximo 20 caracteres")
        @Schema(description = "Código da disciplina", example = "ES101-T")
        String code
) {
}
