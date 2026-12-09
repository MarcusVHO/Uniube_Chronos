package com.marcus.chronos.shared.exception.handler;

import com.marcus.chronos.shared.exception.user.EmailAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.user.RaAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.user.UserNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new FakeController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void handlesModuleExceptions() throws Exception {
        assertError(mockMvc.perform(get("/email")), 409, "EMAIL_JA_CADASTRADO");
        assertError(mockMvc.perform(get("/ra")), 409, "RA_JA_CADASTRADO");
        assertError(mockMvc.perform(get("/usuario")), 404, "USUARIO_NAO_ENCONTRADO");
    }

    @Test
    void handlesInvalidFields() throws Exception {
        assertError(mockMvc.perform(post("/body").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}")),
                400, "DADOS_INVALIDOS");
    }

    @Test
    void handlesSpringErrors() throws Exception {
        assertError(mockMvc.perform(post("/body").contentType(MediaType.APPLICATION_JSON).content("{")),
                400, "REQUISICAO_INVALIDA");
        assertError(mockMvc.perform(post("/email")), 405, "METODO_NAO_PERMITIDO");
    }

    @Test
    void hidesUnexpectedErrorDetails() throws Exception {
        assertError(mockMvc.perform(get("/erro")), 500, "ERRO_INTERNO")
                .andExpect(jsonPath("$.descricao").value("Erro interno no servidor"));
    }

    private ResultActions assertError(ResultActions result, int code, String mensagem) throws Exception {
        return result.andExpect(status().is(code))
                .andExpect(jsonPath("$.mensagem").value(mensagem))
                .andExpect(jsonPath("$.descricao").isNotEmpty())
                .andExpect(jsonPath("$.status").value(code));
    }

    record Body(@NotBlank String name) {
    }

    @RestController
    static class FakeController {

        @GetMapping("/email")
        void email() {
            throw new EmailAlreadyRegisteredException();
        }

        @GetMapping("/ra")
        void ra() {
            throw new RaAlreadyRegisteredException();
        }

        @GetMapping("/usuario")
        void userNotFound() {
            throw new UserNotFoundException(1L);
        }

        @GetMapping("/erro")
        void unexpectedError() {
            throw new IllegalStateException("detalhe interno");
        }

        @PostMapping("/body")
        void body(@Valid @RequestBody Body body) {
        }
    }
}
