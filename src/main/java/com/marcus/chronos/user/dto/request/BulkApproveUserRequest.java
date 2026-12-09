package com.marcus.chronos.user.dto.request;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BulkApproveUserRequest(
        @NotEmpty(message = "é obrigatória")
        @Size(max = 500, message = "deve ter no máximo 500 RAs")
        @ArraySchema(schema = @Schema(description = "Registro Acadêmico", example = "1234"))
        List<@NotBlank(message = "não pode ser vazio") String> ras
) {
}
