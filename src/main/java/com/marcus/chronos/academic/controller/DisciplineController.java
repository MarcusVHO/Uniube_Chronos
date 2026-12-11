package com.marcus.chronos.academic.controller;

import com.marcus.chronos.academic.dto.request.LinkProfessorRequest;
import com.marcus.chronos.academic.dto.request.RegisterDisciplineRequest;
import com.marcus.chronos.academic.dto.response.ProfessorDisciplineResponse;
import com.marcus.chronos.academic.service.LinkProfessorToDisciplineService;
import com.marcus.chronos.academic.dto.response.DisciplineResponse;
import com.marcus.chronos.academic.service.ListDisciplinesService;
import com.marcus.chronos.academic.service.RegisterDisciplineService;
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
@RequestMapping("/disciplinas")
@RequiredArgsConstructor
@Tag(name = "Disciplinas", description = "Cadastro e consulta de disciplinas teóricas e práticas por campus")
public class DisciplineController {

    private final RegisterDisciplineService registerDisciplineService;
    private final ListDisciplinesService listDisciplinesService;
    private final LinkProfessorToDisciplineService linkProfessorToDisciplineService;

    @Operation(summary = "Cadastrar disciplina",
            description = "Parte teórica ou prática de uma matéria em um campus. Apenas administrador.")
    @ApiResponse(responseCode = "201", description = "Disciplina cadastrada",
            content = @Content(schema = @Schema(implementation = DisciplineResponse.class)))
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "MATERIA_NAO_ENCONTRADA ou CAMPUS_NAO_ENCONTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "DISCIPLINA_JA_CADASTRADA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DisciplineResponse register(@Valid @RequestBody RegisterDisciplineRequest request) {
        return registerDisciplineService.register(request);
    }

    @Operation(summary = "Listar disciplinas",
            description = "Ordenadas por matéria e tipo, com filtro opcional por campus. Qualquer usuário autenticado.")
    @ApiResponse(responseCode = "200", description = "Lista de disciplinas", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public List<DisciplineResponse> list(@RequestParam(required = false) Long campusId) {
        return listDisciplinesService.list(campusId);
    }

    @Operation(summary = "Vincular professor à disciplina",
            description = "O usuário precisa ser DOCENTE e ATIVO. Mais de um professor pode ser vinculado à mesma disciplina. Apenas administrador.")
    @ApiResponse(responseCode = "201", description = "Professor vinculado",
            content = @Content(schema = @Schema(implementation = ProfessorDisciplineResponse.class)))
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "DISCIPLINA_NAO_ENCONTRADA ou USUARIO_NAO_ENCONTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "SITUACAO_INVALIDA (não é professor ativo) ou VINCULO_JA_CADASTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/{disciplineId}/professores")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfessorDisciplineResponse linkProfessor(@PathVariable Long disciplineId,
                                                     @Valid @RequestBody LinkProfessorRequest request) {
        return linkProfessorToDisciplineService.link(disciplineId, request.professorId());
    }
}
