package com.marcus.chronos.user.controller;

import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProfessorQueryEndpointTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository repository;

    private MockMvc mockMvc;
    private User ana;
    private User student;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        save("QT-2", "Zzteste Bruno", UserRole.DOCENTE, UserStatus.INATIVO);
        ana = save("QT-1", "Zzteste Ana", UserRole.DOCENTE, UserStatus.ATIVO);
        student = save("QT-3", "Zzteste Carla", UserRole.ESTUDANTE, UserStatus.ATIVO);
    }

    @Test
    void listsOnlyProfessorsOrderedByName() throws Exception {
        mockMvc.perform(get("/users/professores").param("name", "zzTESTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.content[0].name").value("Zzteste Ana"))
                .andExpect(jsonPath("$.content[1].name").value("Zzteste Bruno"))
                .andExpect(jsonPath("$.content[0].passwordHash").doesNotExist());
    }

    @Test
    void combinesFilters() throws Exception {
        mockMvc.perform(get("/users/professores").param("ra", "qt-").param("status", "INATIVO"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].ra").value("QT-2"));
        mockMvc.perform(get("/users/professores").param("name", "zzteste%"))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void paginatesAndLimitsPageSize() throws Exception {
        mockMvc.perform(get("/users/professores").param("name", "zzteste").param("page", "1").param("size", "1"))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].name").value("Zzteste Bruno"));
        mockMvc.perform(get("/users/professores").param("size", "1000"))
                .andExpect(jsonPath("$.size").value(100));
    }

    @Test
    void findsProfessorById() throws Exception {
        mockMvc.perform(get("/users/professores/{id}", ana.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ra").value("QT-1"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        mockMvc.perform(get("/users/professores/{id}", student.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("USUARIO_NAO_ENCONTRADO"));
    }

    @Test
    void rejectsInvalidParameters() throws Exception {
        mockMvc.perform(get("/users/professores").param("status", "X")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/users/professores/abc")).andExpect(status().isBadRequest());
    }

    private User save(String ra, String name, UserRole role, UserStatus status) {
        return repository.save(new User(ra, name, ra + "@teste.com", "hash", role, status));
    }
}
