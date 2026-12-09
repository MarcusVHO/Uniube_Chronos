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
class CityEndpointTest {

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
        admin = save("CID-1", UserRole.ADMIN);
        professor = save("CID-2", UserRole.DOCENTE);
    }

    @Test
    void adminRegistersCityWithNormalizedFields() throws Exception {
        register(admin, "{\"name\":\"  Uberaba \",\"state\":\"mg\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Uberaba"))
                .andExpect(jsonPath("$.state").value("MG"));
    }

    @Test
    void rejectsRepeatedCityIgnoringCaseButAcceptsSameNameInAnotherState() throws Exception {
        register(admin, "{\"name\":\"Uberaba\",\"state\":\"MG\"}").andExpect(status().isCreated());

        register(admin, "{\"name\":\"UBERABA\",\"state\":\"mg\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("CIDADE_JA_CADASTRADA"));
        register(admin, "{\"name\":\"Uberaba\",\"state\":\"SP\"}").andExpect(status().isCreated());
    }

    @Test
    void rejectsInvalidFields() throws Exception {
        register(admin, "{\"name\":\"\",\"state\":\"MGX\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("DADOS_INVALIDOS"));
        register(admin, "{\"state\":\"MG\"}").andExpect(status().isBadRequest());
        register(admin, "{\"name\":\"Uberaba\"}").andExpect(status().isBadRequest());
    }

    @Test
    void onlyAdminRegistersAndAnonymousIsRefused() throws Exception {
        String body = "{\"name\":\"Uberaba\",\"state\":\"MG\"}";

        register(professor, body).andExpect(status().isForbidden());
        mockMvc.perform(request(HttpMethod.POST, "/cidades").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anyAuthenticatedUserListsCitiesOrderedByName() throws Exception {
        register(admin, "{\"name\":\"Uberlândia\",\"state\":\"MG\"}");
        register(admin, "{\"name\":\"Araxá\",\"state\":\"MG\"}");

        mockMvc.perform(request(HttpMethod.GET, "/cidades").header("Authorization", bearer(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Araxá"))
                .andExpect(jsonPath("$[1].name").value("Uberlândia"));
        mockMvc.perform(request(HttpMethod.GET, "/cidades")).andExpect(status().isUnauthorized());
    }

    private ResultActions register(User actor, String body) throws Exception {
        return mockMvc.perform(request(HttpMethod.POST, "/cidades")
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
