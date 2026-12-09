package com.marcus.chronos.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record BulkApproveUserResponse(
        @Schema(description = "Resumo da operação", example = "2 cadastros aprovados")
        String message,

        @Schema(description = "Quantidade de aprovados", example = "2")
        int approvedCount,

        @Schema(description = "RAs aprovados")
        List<String> approved,

        @Schema(description = "RAs sem estudante correspondente")
        List<String> notFound,

        @Schema(description = "RAs de estudantes que não estavam pendentes")
        List<String> alreadyProcessed
) {
}
