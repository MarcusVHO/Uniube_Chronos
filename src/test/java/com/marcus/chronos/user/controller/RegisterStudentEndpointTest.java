package com.marcus.chronos.user.controller;

import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RegisterStudentEndpointTest {

    private static final String BODY = """
            {"ra":"1234","name":"Ana","email":"estudante@teste.com","password":"senha-secreta"}""";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void createsPendingStudent() throws Exception {
        register(BODY)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Cadastro enviado e em análise"))
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.email").doesNotExist());

        User saved = repository.findByEmail("estudante@teste.com").orElseThrow();
        assertTrue(passwordEncoder.matches("senha-secreta", saved.getPasswordHash()));
    }

    @Test
    void appearsInApprovalQueue() throws Exception {
        register(BODY);

        mockMvc.perform(get("/users").param("status", "PENDENTE").param("ra", "1234"))
                .andExpect(jsonPath("$.content[0].email").value("estudante@teste.com"))
                .andExpect(jsonPath("$.content[0].role").value("ESTUDANTE"));
    }

    @Test
    void rejectsDuplicatedEmail() throws Exception {
        register(BODY);

        register(BODY.replace("1234", "5678"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("EMAIL_JA_CADASTRADO"));
    }

    @Test
    void rejectsDuplicatedRa() throws Exception {
        register(BODY);

        register(BODY.replace("estudante@", "outra@"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("RA_JA_CADASTRADO"));
    }

    @Test
    void resendsRejectedRegistrationWithTheSameEmail() throws Exception {
        registerAndReject();

        register(BODY.replace("Ana", "Ana Corrigida").replace("senha-secreta", "outra-senha-123"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE"));

        User saved = repository.findByRa("1234").orElseThrow();
        assertEquals(UserStatus.PENDENTE, saved.getStatus());
        assertEquals("Ana Corrigida", saved.getName());
        assertNull(saved.getRejectionReason());
        assertTrue(passwordEncoder.matches("outra-senha-123", saved.getPasswordHash()));
        mockMvc.perform(get("/users").param("status", "PENDENTE").param("ra", "1234"))
                .andExpect(jsonPath("$.content[0].rejectionReason").doesNotExist());
    }

    @Test
    void resendsRejectedRegistrationWithCorrectedEmailAndTheSamePassword() throws Exception {
        registerAndReject();

        register(BODY.replace("estudante@", "corrigido@")).andExpect(status().isCreated());

        User saved = repository.findByRa("1234").orElseThrow();
        assertEquals("corrigido@teste.com", saved.getEmail());
        assertEquals(UserStatus.PENDENTE, saved.getStatus());
    }

    @Test
    void refusesRejectedRegistrationWithoutProofOfOwnership() throws Exception {
        registerAndReject();

        register(BODY.replace("estudante@", "corrigido@").replace("senha-secreta", "outra-senha-123"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("RA_JA_CADASTRADO"));
        assertEquals(UserStatus.REJEITADO, repository.findByRa("1234").orElseThrow().getStatus());
    }

    @Test
    void refusesCorrectedEmailOfAnotherUser() throws Exception {
        registerAndReject();
        repository.saveAndFlush(new User("9999", "Outro", "ocupado@teste.com", "hash",
                UserRole.ESTUDANTE, UserStatus.ATIVO));

        register(BODY.replace("estudante@", "ocupado@"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("EMAIL_JA_CADASTRADO"));
    }

    @Test
    void keepsRefusingRepeatedRaInOtherStatuses() throws Exception {
        for (UserStatus status : List.of(UserStatus.PENDENTE, UserStatus.ATIVO, UserStatus.INATIVO)) {
            register(BODY.replace("1234", "ra-" + status).replace("estudante@", status + "@"));
            User user = repository.findByRa("ra-" + status).orElseThrow();
            user.setStatus(status);
            repository.saveAndFlush(user);

            register(BODY.replace("1234", "ra-" + status).replace("estudante@", status + "@"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.mensagem").value("RA_JA_CADASTRADO"));
        }
    }

    @Test
    void rejectsMissingRa() throws Exception {
        register(BODY.replace("\"ra\":\"1234\",", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.descricao").value("Campos inválidos: ra é obrigatório"));
    }

    @Test
    void rejectsInvalidFields() throws Exception {
        register("{\"name\":\"\",\"email\":\"invalido\",\"password\":\"123\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("DADOS_INVALIDOS"));

        register("{\"ra\":\"9\",\"name\":\"Ana\",\"email\":\"a@teste.com\",\"password\":\"" + "é".repeat(40) + "\"}")
                .andExpect(status().isBadRequest());
    }

    private void registerAndReject() throws Exception {
        register(BODY);
        User user = repository.findByRa("1234").orElseThrow();
        user.setStatus(UserStatus.REJEITADO);
        user.setRejectionReason("Dados incorretos");
        repository.saveAndFlush(user);
    }

    private ResultActions register(String body) throws Exception {
        return mockMvc.perform(post("/users/estudantes/solicitacoes").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
