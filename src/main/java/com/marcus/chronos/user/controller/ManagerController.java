package com.marcus.chronos.user.controller;

import com.marcus.chronos.shared.exception.response.ErrorResponse;
import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.service.registration.RegisterManagerService;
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
@RequestMapping("/users/gestores")
@RequiredArgsConstructor
@Tag(name = "Gestores", description = "Cadastro de gestores de curso")
public class ManagerController {

    private final RegisterManagerService registerManagerService;

    @Operation(summary = "Cadastrar gestor de curso",
            description = "Cria um usuário GESTOR com status ATIVO. Apenas administrador.")
    @ApiResponse(responseCode = "201", description = "Gestor cadastrado",
            content = @Content(schema = @Schema(implementation = UserResponse.class)))
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "RA_JA_CADASTRADO ou EMAIL_JA_CADASTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerManager(@Valid @RequestBody RegisterUserRequest request) {
        return registerManagerService.register(request);
    }
}
