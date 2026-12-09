package com.marcus.chronos.user.controller;

import com.marcus.chronos.shared.exception.response.ErrorResponse;
import com.marcus.chronos.user.dto.request.BulkApproveUserRequest;
import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.dto.response.BulkApproveUserResponse;
import com.marcus.chronos.user.dto.response.RegistrationRequestResponse;
import com.marcus.chronos.user.service.approval.BulkApproveStudentRegistrationService;
import com.marcus.chronos.user.service.registration.RequestStudentRegistrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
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
@RequestMapping("/users/estudantes")
@RequiredArgsConstructor
@Tag(name = "Estudantes", description = "Solicitação e aprovação em massa de cadastros de estudantes")
public class StudentController {

    private final RequestStudentRegistrationService requestStudentRegistrationService;
    private final BulkApproveStudentRegistrationService bulkApproveStudentRegistrationService;

    @Operation(summary = "Solicitar cadastro de estudante",
            description = "Rota pública. O cadastro fica PENDENTE até ser aprovado. "
                    + "Um cadastro REJEITADO é reaberto se o RA vier com o mesmo e-mail ou a mesma senha do cadastro original.")
    @SecurityRequirements
    @ApiResponse(responseCode = "201", description = "Solicitação registrada", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "RA_JA_CADASTRADO ou EMAIL_JA_CADASTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/solicitacoes")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistrationRequestResponse requestRegistration(@Valid @RequestBody RegisterUserRequest request) {
        return requestStudentRegistrationService.request(request);
    }

    @Operation(summary = "Aprovar cadastros em massa por RA", description = "Apenas administrador.")
    @ApiResponse(responseCode = "200", description = "Resumo da operação", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/aprovacao-em-massa")
    public BulkApproveUserResponse bulkApprove(@Valid @RequestBody BulkApproveUserRequest request) {
        return bulkApproveStudentRegistrationService.approve(request);
    }
}
