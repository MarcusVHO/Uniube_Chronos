package com.marcus.chronos.enrollment.controller;

import com.marcus.chronos.enrollment.dto.request.RequestEnrollmentRequest;
import com.marcus.chronos.enrollment.dto.response.EnrollmentResponse;
import com.marcus.chronos.enrollment.enums.EnrollmentStatus;
import com.marcus.chronos.enrollment.service.CancelEnrollmentService;
import com.marcus.chronos.enrollment.service.ListMyEnrollmentsService;
import com.marcus.chronos.enrollment.service.RequestEnrollmentService;
import com.marcus.chronos.shared.exception.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/acompanhamentos")
@RequiredArgsConstructor
@Tag(name = "Acompanhamentos", description = "Acompanhamento de turmas pelo estudante")
public class EnrollmentController {

    private final RequestEnrollmentService requestEnrollmentService;
    private final ListMyEnrollmentsService listMyEnrollmentsService;
    private final CancelEnrollmentService cancelEnrollmentService;

    @Operation(summary = "Solicitar acompanhamento de turma",
            description = "Cria a solicitação como PENDING. Uma solicitação REJECTED ou CANCELED pode ser reenviada. Apenas estudante.")
    @ApiResponse(responseCode = "201", description = "Solicitação registrada",
            content = @Content(schema = @Schema(implementation = EnrollmentResponse.class)))
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "TURMA_NAO_ENCONTRADA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "ACOMPANHAMENTO_JA_SOLICITADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse request(@Valid @RequestBody RequestEnrollmentRequest request) {
        return requestEnrollmentService.request(request.schoolClassId());
    }

    @Operation(summary = "Listar meus acompanhamentos",
            description = "Do mais recente para o mais antigo, com filtro opcional por situação. Apenas estudante, apenas os próprios.")
    @ApiResponse(responseCode = "200", description = "Lista de acompanhamentos", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public List<EnrollmentResponse> list(@RequestParam(required = false) EnrollmentStatus status) {
        return listMyEnrollmentsService.list(status);
    }

    @Operation(summary = "Cancelar acompanhamento",
            description = "Para de acompanhar a turma (PENDING ou APPROVED vira CANCELED). Apenas estudante, apenas o próprio acompanhamento.")
    @ApiResponse(responseCode = "200", description = "Acompanhamento cancelado",
            content = @Content(schema = @Schema(implementation = EnrollmentResponse.class)))
    @ApiResponse(responseCode = "400", description = "REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "ACOMPANHAMENTO_NAO_ENCONTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "SITUACAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping("/{id}/cancelar")
    public EnrollmentResponse cancel(@PathVariable Long id) {
        return cancelEnrollmentService.cancel(id);
    }
}
