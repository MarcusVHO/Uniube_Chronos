package com.marcus.chronos.auth.controller;

import com.marcus.chronos.auth.dto.request.LoginRequest;
import com.marcus.chronos.auth.dto.response.TokenResponse;
import com.marcus.chronos.auth.service.LoginService;
import com.marcus.chronos.shared.exception.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Login por RA e senha")
public class AuthController {

    private final LoginService loginService;

    @Operation(summary = "Entrar", description = "Rota pública. Apenas usuários ATIVOS recebem o token.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "Token emitido", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "CREDENCIAIS_INVALIDAS",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return loginService.login(request);
    }
}
