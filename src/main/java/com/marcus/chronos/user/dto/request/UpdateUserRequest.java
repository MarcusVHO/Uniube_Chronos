package com.marcus.chronos.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @NotBlank(message = "é obrigatório")
        @Size(max = 150, message = "deve ter no máximo 150 caracteres")
        @Schema(description = "Nome completo", example = "Maria Exemplo")
        String name,

        @NotBlank(message = "é obrigatório")
        @Email(message = "tem formato inválido")
        @Size(max = 150, message = "deve ter no máximo 150 caracteres")
        @Schema(description = "E-mail", example = "maria@exemplo.com")
        String email
) {
}
