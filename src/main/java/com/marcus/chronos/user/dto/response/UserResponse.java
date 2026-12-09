package com.marcus.chronos.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;

import java.time.LocalDateTime;

public record UserResponse(
        @Schema(description = "Identificador interno")
        Long id,
        @Schema(description = "Nome completo")
        String name,
        @Schema(description = "E-mail")
        String email,
        @Schema(description = "Perfil")
        UserRole role,
        @Schema(description = "Registro Acadêmico")
        String ra,
        @Schema(description = "Situação do cadastro")
        UserStatus status,
        @Schema(description = "Id de quem aprovou, se houver")
        Long approvedById,
        @Schema(description = "Data da aprovação, se houver")
        LocalDateTime approvedAt,
        @Schema(description = "Motivo da rejeição, se houver")
        String rejectionReason,
        @Schema(description = "Data de criação")
        LocalDateTime createdAt,
        @Schema(description = "Data da última alteração")
        LocalDateTime updatedAt
) {
}
