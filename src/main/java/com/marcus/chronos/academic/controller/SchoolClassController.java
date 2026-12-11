package com.marcus.chronos.academic.controller;

import com.marcus.chronos.academic.dto.request.LinkProfessorRequest;
import com.marcus.chronos.academic.dto.request.RegisterSchoolClassRequest;
import com.marcus.chronos.academic.dto.response.ProfessorClassResponse;
import com.marcus.chronos.academic.service.AssignProfessorToClassService;
import com.marcus.chronos.academic.dto.response.SchoolClassResponse;
import com.marcus.chronos.academic.service.ListSchoolClassesService;
import com.marcus.chronos.academic.service.RegisterSchoolClassService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/turmas")
@RequiredArgsConstructor
@Tag(name = "Turmas", description = "Cadastro e consulta de turmas das disciplinas")
public class SchoolClassController {

    private final RegisterSchoolClassService registerSchoolClassService;
    private final ListSchoolClassesService listSchoolClassesService;
    private final AssignProfessorToClassService assignProfessorToClassService;

    @Operation(summary = "Cadastrar turma",
            description = "Vinculada a uma disciplina; campus e cidade vêm da disciplina. Apenas administrador.")
    @ApiResponse(responseCode = "201", description = "Turma cadastrada",
            content = @Content(schema = @Schema(implementation = SchoolClassResponse.class)))
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "DISCIPLINA_NAO_ENCONTRADA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "TURMA_JA_CADASTRADA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolClassResponse register(@Valid @RequestBody RegisterSchoolClassRequest request) {
        return registerSchoolClassService.register(request);
    }

    @Operation(summary = "Listar turmas",
            description = "Ordenadas por matéria, período (mais recente primeiro) e código, com filtros opcionais "
                    + "por disciplina e campus. Qualquer usuário autenticado.")
    @ApiResponse(responseCode = "200", description = "Lista de turmas", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public List<SchoolClassResponse> list(@RequestParam(required = false) Long disciplineId,
                                          @RequestParam(required = false) Long campusId) {
        return listSchoolClassesService.list(disciplineId, campusId);
    }

    @Operation(summary = "Delegar turma a um professor",
            description = "O professor precisa ser DOCENTE, ATIVO e já vinculado à disciplina da turma. "
                    + "Mais de um professor pode ser delegado à mesma turma. Apenas administrador.")
    @ApiResponse(responseCode = "201", description = "Turma delegada",
            content = @Content(schema = @Schema(implementation = ProfessorClassResponse.class)))
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "TURMA_NAO_ENCONTRADA ou USUARIO_NAO_ENCONTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409",
            description = "SITUACAO_INVALIDA (não é professor ativo), PROFESSOR_SEM_VINCULO_COM_DISCIPLINA ou VINCULO_JA_CADASTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/{classId}/professores")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfessorClassResponse assignProfessor(@PathVariable Long classId,
                                                  @Valid @RequestBody LinkProfessorRequest request) {
        return assignProfessorToClassService.assign(classId, request.professorId());
    }
}
