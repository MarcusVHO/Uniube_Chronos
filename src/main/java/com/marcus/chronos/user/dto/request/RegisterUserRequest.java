package com.marcus.chronos.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record RegisterUserRequest(
        @NotBlank(message = "é obrigatório")
        @Size(max = 20, message = "deve ter no máximo 20 caracteres")
        @Schema(description = "Registro Acadêmico, usado no login", example = "1234")
        String ra,

        @NotBlank(message = "é obrigatório")
        @Size(max = 150, message = "deve ter no máximo 150 caracteres")
        @Schema(description = "Nome completo", example = "Maria Exemplo")
        String name,

        @NotBlank(message = "é obrigatório")
        @Email(message = "tem formato inválido")
        @Size(max = 150, message = "deve ter no máximo 150 caracteres")
        @Schema(description = "E-mail, não usado no login", example = "maria@exemplo.com")
        String email,

        @NotBlank(message = "é obrigatória")
        @Size(min = 8, max = 72, message = "deve ter de 8 a 72 caracteres")
        @Schema(description = "Senha de 8 a 72 caracteres", example = "senha-de-exemplo")
        String password
) {

    // O BCrypt limita a senha a 72 bytes, e caracteres acentuados ocupam mais de um
    @Schema(hidden = true)
    @AssertTrue(message = "excede o tamanho máximo")
    public boolean isPasswordWithinByteLimit() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    // Evita que a senha apareça em logs
    @Override
    public String toString() {
        return "RegisterUserRequest[]";
    }
}
