package com.marcus.chronos.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record ResetPasswordRequest(
        @NotBlank(message = "é obrigatório")
        @Size(max = 100, message = "é inválido")
        @Schema(description = "Token recebido por e-mail")
        String token,

        @NotBlank(message = "é obrigatória")
        @Size(min = 8, max = 72, message = "deve ter de 8 a 72 caracteres")
        @Schema(description = "Nova senha de 8 a 72 caracteres", example = "nova-senha-de-exemplo")
        String newPassword
) {

    // O BCrypt limita a senha a 72 bytes, e caracteres acentuados ocupam mais de um
    @Schema(hidden = true)
    @AssertTrue(message = "excede o tamanho máximo")
    public boolean isPasswordWithinByteLimit() {
        return newPassword == null || newPassword.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    // Evita que o token e a senha apareçam em logs
    @Override
    public String toString() {
        return "ResetPasswordRequest[]";
    }
}
