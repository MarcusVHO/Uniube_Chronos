package com.marcus.chronos.academic.dto.response;

import com.marcus.chronos.academic.enums.DisciplineType;
import io.swagger.v3.oas.annotations.media.Schema;

public record DisciplineResponse(
        @Schema(description = "Identificador interno")
        Long id,
        @Schema(description = "Código da disciplina")
        String code,
        @Schema(description = "Teórica ou prática")
        DisciplineType type,
        @Schema(description = "Id da matéria")
        Long subjectId,
        @Schema(description = "Nome da matéria")
        String subjectName,
        @Schema(description = "Id do campus")
        Long campusId
) {
}
