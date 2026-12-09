package com.marcus.chronos.user.dto.response;

import com.marcus.chronos.user.enums.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;

public record RegistrationRequestResponse(
        @Schema(description = "Mensagem para o estudante", example = "Cadastro enviado e em análise")
        String message,

        @Schema(description = "Situação do cadastro", example = "PENDENTE")
        UserStatus status
) {
}
