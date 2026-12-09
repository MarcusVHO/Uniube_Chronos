package com.marcus.chronos.academic.dto.request;

import com.marcus.chronos.academic.enums.Shift;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterSchoolClassRequest(
        @NotNull(message = "é obrigatória")
        @Schema(description = "Id da disciplina", example = "1")
        Long disciplineId,

        @NotBlank(message = "é obrigatório")
        @Size(max = 20, message = "deve ter no máximo 20 caracteres")
        @Schema(description = "Código da turma", example = "A")
        String code,

        @NotBlank(message = "é obrigatório")
        @Pattern(regexp = "^\\d{4}\\.[12]$", message = "deve estar no formato AAAA.S, com semestre 1 ou 2")
        @Schema(description = "Período letivo, no formato AAAA.S", example = "2026.2")
        String period,

        @NotNull(message = "é obrigatório")
        @Schema(description = "Turno")
        Shift shift
) {
}
