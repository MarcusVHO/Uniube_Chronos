package com.marcus.chronos.auth.controller;

import com.marcus.chronos.auth.dto.request.LoginRequest;
import com.marcus.chronos.auth.dto.request.PasswordResetRequest;
import com.marcus.chronos.auth.dto.request.ResetPasswordRequest;
import com.marcus.chronos.auth.service.RequestPasswordResetService;
import com.marcus.chronos.auth.service.ResetPasswordService;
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
import com.marcus.chronos.auth.dto.request.RefreshTokenRequest;
import com.marcus.chronos.auth.service.SessionService;
import com.marcus.chronos.shared.connector.TokenIssuer;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.ResponseStatus;
import java.util.UUID;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Login, renovação de token, logout e redefinição de senha")
public class AuthController {

    private final LoginService loginService;
    private final SessionService sessionService;
    private final RequestPasswordResetService requestPasswordResetService;
    private final ResetPasswordService resetPasswordService;

    @Operation(summary = "Entrar", description = "Rota pública. Apenas usuários ATIVOS recebem o token.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "Token emitido", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "CREDENCIAIS_INVALIDAS",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "429", description = "LOGIN_BLOQUEADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return loginService.login(request);
    }

    @Operation(summary = "Renovar token", description = "Rota pública. Devolve um novo par e invalida o refresh token usado.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "Tokens renovados", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "REFRESH_TOKEN_INVALIDO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return sessionService.refresh(request.refreshToken());
    }

    @Operation(summary = "Sair", description = "Encerra a sessão do token usado.")
    @ApiResponse(responseCode = "204", description = "Sessão encerrada")
    @ApiResponse(responseCode = "401", description = "NAO_AUTENTICADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal Jwt jwt) {
        sessionService.close(UUID.fromString(jwt.getClaimAsString(TokenIssuer.SESSION_CLAIM)));
    }

    @Operation(summary = "Solicitar redefinição de senha",
            description = "Rota pública. Envia o link ao e-mail cadastrado de um usuário ATIVO. A resposta é a mesma exista o RA ou não.")
    @SecurityRequirements
    @ApiResponse(responseCode = "204", description = "Pedido recebido")
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/senha/solicitar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        requestPasswordResetService.request(request.ra());
    }

    @Operation(summary = "Redefinir senha",
            description = "Rota pública. O token é de uso único; a redefinição encerra todas as sessões do usuário.")
    @SecurityRequirements
    @ApiResponse(responseCode = "204", description = "Senha redefinida")
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS, REQUISICAO_INVALIDA ou TOKEN_REDEFINICAO_INVALIDO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/senha/redefinir")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        resetPasswordService.reset(request.token(), request.newPassword());
    }
}
