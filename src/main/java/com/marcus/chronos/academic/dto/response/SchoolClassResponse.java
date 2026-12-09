package com.marcus.chronos.academic.dto.response;

import com.marcus.chronos.academic.enums.DisciplineType;
import com.marcus.chronos.academic.enums.Shift;
import io.swagger.v3.oas.annotations.media.Schema;

public record SchoolClassResponse(
        @Schema(description = "Identificador interno")
        Long id,
        @Schema(description = "Código da turma")
        String code,
        @Schema(description = "Período letivo")
        String period,
        @Schema(description = "Turno")
        Shift shift,
        @Schema(description = "Id da disciplina")
        Long disciplineId,
        @Schema(description = "Nome da matéria da disciplina")
        String subjectName,
        @Schema(description = "Teórica ou prática")
        DisciplineType disciplineType,
        @Schema(description = "Id do campus, herdado da disciplina")
        Long campusId,
        @Schema(description = "Id da cidade, herdada do campus")
        Long cityId
) {
}
