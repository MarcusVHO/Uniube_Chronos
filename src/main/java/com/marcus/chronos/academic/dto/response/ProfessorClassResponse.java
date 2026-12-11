package com.marcus.chronos.academic.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record ProfessorClassResponse(
        @Schema(description = "Identificador da delegação")
        Long id,
        @Schema(description = "Id do professor")
        Long professorId,
        @Schema(description = "Nome do professor")
        String professorName,
        @Schema(description = "Id da turma")
        Long schoolClassId
) {
}
