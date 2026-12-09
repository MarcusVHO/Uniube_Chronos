package com.marcus.chronos.academic.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record SubjectResponse(
        @Schema(description = "Identificador interno")
        Long id,
        @Schema(description = "Nome da matéria")
        String name,
        @Schema(description = "Código da matéria")
        String code
) {
}
