package com.marcus.chronos.academic.controller;

import com.marcus.chronos.academic.dto.request.RegisterSubjectRequest;
import com.marcus.chronos.academic.dto.response.SubjectResponse;
import com.marcus.chronos.academic.service.ListSubjectsService;
import com.marcus.chronos.academic.service.RegisterSubjectService;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/materias")
@RequiredArgsConstructor
@Tag(name = "Matérias", description = "Cadastro e consulta de matérias (disciplina mãe)")
public class SubjectController {

    private final RegisterSubjectService registerSubjectService;
    private final ListSubjectsService listSubjectsService;

    @Operation(summary = "Cadastrar matéria", description = "Apenas administrador.")
    @ApiResponse(responseCode = "201", description = "Matéria cadastrada",
            content = @Content(schema = @Schema(implementation = SubjectResponse.class)))
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "MATERIA_JA_CADASTRADA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubjectResponse register(@Valid @RequestBody RegisterSubjectRequest request) {
        return registerSubjectService.register(request);
    }

    @Operation(summary = "Listar matérias", description = "Ordenadas por nome. Qualquer usuário autenticado.")
    @ApiResponse(responseCode = "200", description = "Lista de matérias", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public List<SubjectResponse> list() {
        return listSubjectsService.list();
    }
}
