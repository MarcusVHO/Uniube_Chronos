package com.marcus.chronos.shared.exception.response;

import io.swagger.v3.oas.annotations.media.Schema;
public record ErrorResponse(
        @Schema(description = "Código do erro", example = "DADOS_INVALIDOS")
        String mensagem,

        @Schema(description = "Texto legível", example = "Campos inválidos: ra é obrigatório")
        String descricao,

        @Schema(description = "Status HTTP", example = "400")
        int status
) {
}
