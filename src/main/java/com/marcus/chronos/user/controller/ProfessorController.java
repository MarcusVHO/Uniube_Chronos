package com.marcus.chronos.user.controller;

import com.marcus.chronos.shared.exception.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.service.RegisterProfessorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.marcus.chronos.shared.response.PageResponse;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.service.FindUserService;
import com.marcus.chronos.user.service.ListUsersService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users/professores")
@RequiredArgsConstructor
@Tag(name = "Professores", description = "Cadastro e consulta de professores")
public class ProfessorController {

    private final RegisterProfessorService registerProfessorService;
    private final ListUsersService listUsersService;
    private final FindUserService findUserService;

    @Operation(summary = "Cadastrar professor",
            description = "Cria um usuário DOCENTE com status ATIVO. Ainda não exige autenticação.")
    @ApiResponse(responseCode = "201", description = "Professor cadastrado",
            content = @Content(schema = @Schema(implementation = UserResponse.class)))
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "RA_JA_CADASTRADO ou EMAIL_JA_CADASTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerProfessor(@Valid @RequestBody RegisterUserRequest request) {
        return registerProfessorService.register(request);
    }

    @Operation(summary = "Listar professores",
            description = "Lista paginada e ordenada por nome. Ainda não exige autenticação.")
    @ApiResponse(responseCode = "200", description = "Página de professores", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public PageResponse<UserResponse> listProfessors(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String ra,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return listUsersService.list(UserRole.DOCENTE, name, ra, status, page, size);
    }

    @Operation(summary = "Consultar professor", description = "Ainda não exige autenticação.")
    @ApiResponse(responseCode = "200", description = "Professor encontrado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "USUARIO_NAO_ENCONTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public UserResponse findProfessor(@PathVariable Long id) {
        return findUserService.find(UserRole.DOCENTE, id);
    }
}
