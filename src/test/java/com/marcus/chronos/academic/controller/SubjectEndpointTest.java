package com.marcus.chronos.academic.controller;

import com.marcus.chronos.auth.service.SessionService;
import com.marcus.chronos.shared.connector.PasswordHasher;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SubjectEndpointTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordHasher passwordHasher;
    @Autowired
    private SessionService sessionService;

    private MockMvc mockMvc;
    private User admin;
    private User professor;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        admin = save("MAT-1", UserRole.ADMIN);
        professor = save("MAT-2", UserRole.DOCENTE);
    }

    @Test
    void adminRegistersSubjectWithNormalizedFields() throws Exception {
        register(admin, "{\"name\":\"  Engenharia de Software \",\"code\":\" es101 \"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Engenharia de Software"))
                .andExpect(jsonPath("$.code").value("ES101"));
    }

    @Test
    void rejectsRepeatedCodeIgnoringCase() throws Exception {
        register(admin, "{\"name\":\"Engenharia de Software\",\"code\":\"ES101\"}").andExpect(status().isCreated());

        register(admin, "{\"name\":\"Outra\",\"code\":\"es101\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("MATERIA_JA_CADASTRADA"));
    }

    @Test
    void rejectsInvalidFields() throws Exception {
        register(admin, "{\"name\":\"\",\"code\":\"" + "X".repeat(21) + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("DADOS_INVALIDOS"));
        register(admin, "{\"name\":\"Banco de Dados\"}").andExpect(status().isBadRequest());
    }

    @Test
    void onlyAdminRegistersAndAnonymousIsRefused() throws Exception {
        String body = "{\"name\":\"Banco de Dados\",\"code\":\"BD1\"}";

        register(professor, body).andExpect(status().isForbidden());
        mockMvc.perform(request(HttpMethod.POST, "/materias").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anyAuthenticatedUserListsSubjectsOrderedByName() throws Exception {
        register(admin, "{\"name\":\"Redes\",\"code\":\"RD1\"}");
        register(admin, "{\"name\":\"Algoritmos\",\"code\":\"AL1\"}");

        mockMvc.perform(request(HttpMethod.GET, "/materias").header("Authorization", bearer(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Algoritmos"))
                .andExpect(jsonPath("$[1].name").value("Redes"));
        mockMvc.perform(request(HttpMethod.GET, "/materias")).andExpect(status().isUnauthorized());
    }

    private ResultActions register(User actor, String body) throws Exception {
        return mockMvc.perform(request(HttpMethod.POST, "/materias")
                .header("Authorization", bearer(actor))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private String bearer(User actor) {
        return "Bearer " + sessionService.open(actor.getId()).token();
    }

    private User save(String ra, UserRole role) {
        return userRepository.save(new User(ra, "Nome", ra + "@teste.com", passwordHasher.hash("senha-secreta"),
                role, UserStatus.ATIVO));
    }
}
