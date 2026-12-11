package com.marcus.chronos.academic.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record ProfessorDisciplineResponse(
        @Schema(description = "Identificador do vínculo")
        Long id,
        @Schema(description = "Id do professor")
        Long professorId,
        @Schema(description = "Nome do professor")
        String professorName,
        @Schema(description = "Id da disciplina")
        Long disciplineId
) {
}
