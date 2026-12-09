package com.marcus.chronos.academic.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record CampusResponse(
        @Schema(description = "Identificador interno")
        Long id,
        @Schema(description = "Nome do campus")
        String name,
        @Schema(description = "Id da cidade do campus")
        Long cityId
) {
}
