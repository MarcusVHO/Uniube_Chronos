package com.marcus.chronos.academic.controller;

import com.marcus.chronos.academic.dto.request.RegisterCityRequest;
import com.marcus.chronos.academic.dto.response.CityResponse;
import com.marcus.chronos.academic.service.ListCitiesService;
import com.marcus.chronos.academic.service.RegisterCityService;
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
@RequestMapping("/cidades")
@RequiredArgsConstructor
@Tag(name = "Cidades", description = "Cadastro e consulta de cidades")
public class CityController {

    private final RegisterCityService registerCityService;
    private final ListCitiesService listCitiesService;

    @Operation(summary = "Cadastrar cidade", description = "Apenas administrador.")
    @ApiResponse(responseCode = "201", description = "Cidade cadastrada",
            content = @Content(schema = @Schema(implementation = CityResponse.class)))
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou REQUISICAO_INVALIDA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "CIDADE_JA_CADASTRADA",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CityResponse register(@Valid @RequestBody RegisterCityRequest request) {
        return registerCityService.register(request);
    }

    @Operation(summary = "Listar cidades", description = "Ordenadas por nome. Qualquer usuário autenticado.")
    @ApiResponse(responseCode = "200", description = "Lista de cidades", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "ERRO_INTERNO",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public List<CityResponse> list() {
        return listCitiesService.list();
    }
}
