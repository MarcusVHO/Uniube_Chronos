package com.marcus.chronos.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "é obrigatório")
        @Size(max = 20, message = "deve ter no máximo 20 caracteres")
        @Schema(description = "Registro Acadêmico", example = "1234")
        String ra,

        @NotBlank(message = "é obrigatória")
        @Size(max = 72, message = "deve ter no máximo 72 caracteres")
        @Schema(description = "Senha", example = "senha-de-exemplo")
        String password
) {

    // Evita que a senha apareça em logs
    @Override
    public String toString() {
        return "LoginRequest[]";
    }
}
