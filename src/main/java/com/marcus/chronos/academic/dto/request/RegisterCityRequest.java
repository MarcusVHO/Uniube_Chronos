package com.marcus.chronos.academic.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterCityRequest(
        @NotBlank(message = "é obrigatório")
        @Size(max = 100, message = "deve ter no máximo 100 caracteres")
        @Schema(description = "Nome da cidade", example = "Uberaba")
        String name,

        @NotBlank(message = "é obrigatória")
        @Pattern(regexp = "^[A-Za-z]{2}$", message = "deve ter 2 letras")
        @Schema(description = "Sigla do estado (UF)", example = "MG")
        String state
) {
}
