package com.marcus.chronos.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record TokenResponse(
        @Schema(description = "Token JWT")
        String token,

        @Schema(description = "Tipo do token", example = "Bearer")
        String type,

        @Schema(description = "Validade em segundos", example = "3600")
        long expiresIn,

        @Schema(description = "Usado em /auth/refresh para renovar o token; vale uma única vez")
        String refreshToken
) {
}
