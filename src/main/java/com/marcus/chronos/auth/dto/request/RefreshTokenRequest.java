package com.marcus.chronos.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshTokenRequest(
        @NotBlank(message = "é obrigatório")
        @Size(max = 100, message = "é inválido")
        String refreshToken
) {

    // Evita que o token apareça em logs
    @Override
    public String toString() {
        return "RefreshTokenRequest[]";
    }
}
