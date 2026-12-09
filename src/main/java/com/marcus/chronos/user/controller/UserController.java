package com.marcus.chronos.user.controller;

import com.marcus.chronos.shared.exception.response.ErrorResponse;
import com.marcus.chronos.user.dto.request.RejectUserRequest;
import com.marcus.chronos.user.dto.request.UpdateUserRequest;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.service.status.DeactivateUserService;
import com.marcus.chronos.user.service.status.ReactivateUserService;
import com.marcus.chronos.user.service.approval.RejectUserRegistrationService;
import com.marcus.chronos.user.service.profile.UpdateUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.marcus.chronos.shared.response.PageResponse;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.service.approval.ApproveUserRegistrationService;
import com.marcus.chronos.user.service.profile.FindUserService;
import com.marcus.chronos.user.service.profile.ListUsersService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Usuários", description = "Consulta e ações comuns a todos os perfis")
public class UserController {

    private final ListUsersService listUsersService;
    private final FindUserService findUserService;
    private final UpdateUserService updateUserService;
    private final DeactivateUserService deactivateUserService;
    private final ReactivateUserService reactivateUserService;
    private final ApproveUserRegistrationService approveUserRegistrationService;
    private final RejectUserRegistrationService rejectUserRegistrationService;

    @Operation(summary = "Listar usuários",
            description = "Lista paginada e ordenada por nome. Administrador ou gestor.")
    @ApiResponse(responseCode = "200", description = "Página de usuários", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public PageResponse<UserResponse> list(
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String ra,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return listUsersService.list(role, name, ra, status, page, size);
    }

    @Operation(summary = "Consultar usuário", description = "Administrador ou gestor.")
    @ApiResponse(responseCode = "200", description = "Usuário encontrado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "USUARIO_NAO_ENCONTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public UserResponse find(@PathVariable Long id) {
        return findUserService.find(id);
    }

    @Operation(summary = "Editar usuário", description = "Apenas administrador.")
    @ApiResponse(responseCode = "200", description = "Usuário atualizado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "USUARIO_NAO_ENCONTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "EMAIL_JA_CADASTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return updateUserService.update(id, request);
    }

    @Operation(summary = "Inativar usuário", description = "Administrador (menos a si mesmo) ou gestor (professor e estudante).")
    @ApiResponse(responseCode = "200", description = "Usuário inativado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "USUARIO_NAO_ENCONTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "SITUACAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping("/{id}/inativar")
    public UserResponse deactivate(@PathVariable Long id) {
        return deactivateUserService.deactivate(id);
    }

    @Operation(summary = "Reativar usuário", description = "Administrador ou gestor (professor e estudante).")
    @ApiResponse(responseCode = "200", description = "Usuário reativado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "USUARIO_NAO_ENCONTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "SITUACAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping("/{id}/reativar")
    public UserResponse reactivate(@PathVariable Long id) {
        return reactivateUserService.reactivate(id);
    }

    @Operation(summary = "Aprovar cadastro de estudante",
            description = "Apenas administrador. Grava quem aprovou.")
    @ApiResponse(responseCode = "200", description = "Cadastro aprovado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "USUARIO_NAO_ENCONTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "SITUACAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping("/{id}/aprovar")
    public UserResponse approve(@PathVariable Long id) {
        return approveUserRegistrationService.approve(id);
    }

    @Operation(summary = "Rejeitar cadastro de estudante", description = "Apenas administrador.")
    @ApiResponse(responseCode = "200", description = "Cadastro rejeitado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "USUARIO_NAO_ENCONTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "SITUACAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping("/{id}/rejeitar")
    public UserResponse reject(@PathVariable Long id, @Valid @RequestBody RejectUserRequest request) {
        return rejectUserRegistrationService.reject(id, request);
    }
}
