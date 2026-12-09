package com.marcus.chronos.academic.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterCampusRequest(
        @NotBlank(message = "é obrigatório")
        @Size(max = 100, message = "deve ter no máximo 100 caracteres")
        @Schema(description = "Nome do campus", example = "Campus Aeroporto")
        String name,

        @NotNull(message = "é obrigatória")
        @Schema(description = "Id da cidade do campus", example = "1")
        Long cityId
) {
}
