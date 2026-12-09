package com.marcus.chronos.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectUserRequest(
        @NotBlank(message = "é obrigatório")
        @Size(max = 255, message = "deve ter no máximo 255 caracteres")
        @Schema(description = "Motivo da rejeição", example = "RA não encontrado")
        String rejectionReason
) {
}
