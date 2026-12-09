package com.marcus.chronos.user.controller;

import com.marcus.chronos.auth.service.SessionService;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserEndpointTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository repository;

    @Autowired
    private SessionService sessionService;

    private MockMvc mockMvc;
    private User admin;
    private User manager;

    @BeforeEach
    void setUp() {
        admin = repository.save(new User("UE-0", "Admin", "admin.edicao@teste.com", "hash",
                UserRole.ADMIN, UserStatus.ATIVO));
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .defaultRequest(get("/").header("Authorization", "Bearer " + sessionService.open(admin.getId()).token()))
                .build();
        manager = save("UE-1", "gestor.edicao@teste.com");
        save("UE-2", "outro.edicao@teste.com");
    }

    @Test
    void updatesNameAndEmailOnly() throws Exception {
        update(manager.getId(), "{\"name\":\"Novo Nome\",\"email\":\"Novo.Edicao@teste.com\",\"role\":\"ADMIN\",\"ra\":\"X\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Novo Nome"))
                .andExpect(jsonPath("$.email").value("novo.edicao@teste.com"))
                .andExpect(jsonPath("$.role").value("GESTOR"))
                .andExpect(jsonPath("$.ra").value("UE-1"));
    }

    @Test
    void keepsOwnEmailButRejectsAnotherUsersEmail() throws Exception {
        update(manager.getId(), "{\"name\":\"Nome\",\"email\":\"gestor.edicao@teste.com\"}")
                .andExpect(status().isOk());
        update(manager.getId(), "{\"name\":\"Nome\",\"email\":\"outro.edicao@teste.com\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("EMAIL_JA_CADASTRADO"));
    }

    @Test
    void rejectsInvalidUpdate() throws Exception {
        update(manager.getId(), "{\"name\":\"\",\"email\":\"x\"}").andExpect(status().isBadRequest());
    }

    @Test
    void deactivatesAndReactivatesKeepingTheData() throws Exception {
        change("inativar").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("INATIVO"));
        assertEquals(UserStatus.INATIVO, repository.findById(manager.getId()).orElseThrow().getStatus());
        change("inativar").andExpect(status().isConflict()).andExpect(jsonPath("$.mensagem").value("SITUACAO_INVALIDA"));

        change("reativar").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ATIVO"));
        change("reativar").andExpect(status().isConflict());
    }

    @Test
    void approvesPendingStudentOnlyOnce() throws Exception {
        User student = repository.save(new User("UE-3", "Estudante", "pendente.edicao@teste.com", "hash",
                UserRole.ESTUDANTE, UserStatus.PENDENTE));

        mockMvc.perform(patch("/users/{id}/aprovar", student.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andExpect(jsonPath("$.approvedAt").isNotEmpty())
                .andExpect(jsonPath("$.approvedById").value(admin.getId()));
        mockMvc.perform(patch("/users/{id}/aprovar", student.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("SITUACAO_INVALIDA"));
        mockMvc.perform(patch("/users/{id}/aprovar", -1L)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsPendingStudentOnlyWithReason() throws Exception {
        User student = repository.save(new User("UE-4", "Estudante", "rejeitado.edicao@teste.com", "hash",
                UserRole.ESTUDANTE, UserStatus.PENDENTE));
        String body = "{\"rejectionReason\":\"RA não encontrado\"}";

        reject(student.getId(), "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("DADOS_INVALIDOS"));
        reject(student.getId(), "{\"rejectionReason\":\"  \"}").andExpect(status().isBadRequest());
        assertEquals(UserStatus.PENDENTE, repository.findById(student.getId()).orElseThrow().getStatus());

        reject(student.getId(), body)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJEITADO"))
                .andExpect(jsonPath("$.rejectionReason").value("RA não encontrado"));
        reject(student.getId(), body).andExpect(status().isConflict());
        reject(manager.getId(), body).andExpect(status().isConflict());
        reject(-1L, body).andExpect(status().isNotFound());
    }

    private ResultActions reject(Long id, String body) throws Exception {
        return mockMvc.perform(patch("/users/{id}/rejeitar", id).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void adminCannotDeactivateOwnAccount() throws Exception {
        mockMvc.perform(patch("/users/{id}/inativar", admin.getId()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensagem").value("ACESSO_NEGADO"));
    }

    @Test
    void returnsNotFoundForUnknownUser() throws Exception {
        update(-1L, "{\"name\":\"Nome\",\"email\":\"a@teste.com\"}").andExpect(status().isNotFound());
        mockMvc.perform(patch("/users/{id}/inativar", -1L)).andExpect(status().isNotFound());
        mockMvc.perform(patch("/users/{id}/reativar", -1L)).andExpect(status().isNotFound());
    }

    private ResultActions update(Long id, String body) throws Exception {
        return mockMvc.perform(put("/users/{id}", id).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions change(String action) throws Exception {
        return mockMvc.perform(patch("/users/{id}/" + action, manager.getId()));
    }

    private User save(String ra, String email) {
        return repository.save(new User(ra, "Gestor", email, "hash", UserRole.GESTOR, UserStatus.ATIVO));
    }
}
