package com.marcus.chronos.academic.controller;

import com.marcus.chronos.academic.dto.request.RegisterCampusRequest;
import com.marcus.chronos.academic.dto.response.CampusResponse;
import com.marcus.chronos.academic.service.ListCampusesService;
import com.marcus.chronos.academic.service.RegisterCampusService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/campi")
@RequiredArgsConstructor
@Tag(name = "Campi", description = "Cadastro e consulta de campi")
public class CampusController {

    private final RegisterCampusService registerCampusService;
    private final ListCampusesService listCampusesService;

    @Operation(summary = "Cadastrar campus", description = "Vinculado a uma cidade. Apenas administrador.")
    @ApiResponse(responseCode = "201", description = "Campus cadastrado",
            content = @Content(schema = @Schema(implementation = CampusResponse.class)))
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "CIDADE_NAO_ENCONTRADA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "CAMPUS_JA_CADASTRADO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CampusResponse register(@Valid @RequestBody RegisterCampusRequest request) {
        return registerCampusService.register(request);
    }

    @Operation(summary = "Listar campi",
            description = "Ordenados por nome, com filtro opcional por cidade. Qualquer usuário autenticado.")
    @ApiResponse(responseCode = "200", description = "Lista de campi", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public List<CampusResponse> list(@RequestParam(required = false) Long cityId) {
        return listCampusesService.list(cityId);
    }
}
