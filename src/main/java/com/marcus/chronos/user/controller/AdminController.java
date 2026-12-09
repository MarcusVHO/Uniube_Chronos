package com.marcus.chronos.user.controller;

import com.marcus.chronos.shared.exception.response.ErrorResponse;
import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.service.registration.RegisterAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users/administradores")
@RequiredArgsConstructor
@Tag(name = "Administradores", description = "Cadastro de administradores")
public class AdminController {

    private final RegisterAdminService registerAdminService;

    @Operation(summary = "Cadastrar administrador",
            description = "Cria um usuário ADMIN com status ATIVO. Apenas administrador.")
    @ApiResponse(responseCode = "201", description = "Administrador cadastrado",
            content = @Content(schema = @Schema(implementation = UserResponse.class)))
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "RA_JA_CADASTRADO ou EMAIL_JA_CADASTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerAdmin(@Valid @RequestBody RegisterUserRequest request) {
        return registerAdminService.register(request);
    }
}
