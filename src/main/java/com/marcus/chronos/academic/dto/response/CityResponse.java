package com.marcus.chronos.academic.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record CityResponse(
        @Schema(description = "Identificador interno")
        Long id,
        @Schema(description = "Nome da cidade")
        String name,
        @Schema(description = "Sigla do estado (UF)")
        String state
) {
}
