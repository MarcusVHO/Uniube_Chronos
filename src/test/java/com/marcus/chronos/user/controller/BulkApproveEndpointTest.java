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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BulkApproveEndpointTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository repository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void approvesOnlyPendingStudentsFromMixedList() throws Exception {
        User first = save("BA-1", UserRole.ESTUDANTE, UserStatus.PENDENTE);
        User second = save("BA-2", UserRole.ESTUDANTE, UserStatus.PENDENTE);
        User rejected = save("BA-3", UserRole.ESTUDANTE, UserStatus.REJEITADO);
        User professor = save("BA-4", UserRole.DOCENTE, UserStatus.PENDENTE);

        approve("{\"ras\":[\"BA-1\",\" BA-2 \",\"BA-1\",\"BA-3\",\"BA-4\",\"BA-9\"]}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("2 cadastros aprovados"))
                .andExpect(jsonPath("$.approvedCount").value(2))
                .andExpect(jsonPath("$.approved", contains("BA-1", "BA-2")))
                .andExpect(jsonPath("$.alreadyProcessed", contains("BA-3")))
                .andExpect(jsonPath("$.notFound", contains("BA-4", "BA-9")));

        repository.flush();
        assertEquals(UserStatus.ATIVO, first.getStatus());
        assertEquals(UserStatus.ATIVO, second.getStatus());
        assertEquals(UserStatus.REJEITADO, rejected.getStatus());
        assertEquals(UserStatus.PENDENTE, professor.getStatus());
    }

    @Test
    void rejectsInvalidLists() throws Exception {
        approve("{}").andExpect(status().isBadRequest());
        approve("{\"ras\":[]}").andExpect(status().isBadRequest());
        approve("{\"ras\":[\" \"]}").andExpect(status().isBadRequest());
        approve("{\"ras\":[" + "\"1\",".repeat(500) + "\"1\"]}").andExpect(status().isBadRequest());
    }

    private ResultActions approve(String body) throws Exception {
        return mockMvc.perform(post("/users/estudantes/aprovacao-em-massa")
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private User save(String ra, UserRole role, UserStatus status) {
        return repository.save(new User(ra, "Nome", ra + "@teste.com", "hash", role, status));
    }
}
