package com.marcus.chronos.academic.controller;

import com.marcus.chronos.academic.entity.City;
import com.marcus.chronos.academic.repository.CityRepository;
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
class CampusEndpointTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CityRepository cityRepository;
    @Autowired
    private PasswordHasher passwordHasher;
    @Autowired
    private SessionService sessionService;

    private MockMvc mockMvc;
    private User admin;
    private User professor;
    private City uberaba;
    private City uberlandia;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        admin = save("CMP-1", UserRole.ADMIN);
        professor = save("CMP-2", UserRole.DOCENTE);
        uberaba = cityRepository.save(new City("Uberaba", "MG"));
        uberlandia = cityRepository.save(new City("Uberlândia", "MG"));
    }

    @Test
    void adminRegistersCampusInACity() throws Exception {
        register(admin, body("  Campus Aeroporto ", uberaba.getId()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Campus Aeroporto"))
                .andExpect(jsonPath("$.cityId").value(uberaba.getId()));
    }

    @Test
    void rejectsRepeatedNameInTheSameCityButAcceptsInAnotherCity() throws Exception {
        register(admin, body("Campus Centro", uberaba.getId())).andExpect(status().isCreated());

        register(admin, body("CAMPUS CENTRO", uberaba.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("CAMPUS_JA_CADASTRADO"));
        register(admin, body("Campus Centro", uberlandia.getId())).andExpect(status().isCreated());
    }

    @Test
    void rejectsUnknownCity() throws Exception {
        register(admin, body("Campus Centro", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("CIDADE_NAO_ENCONTRADA"));
    }

    @Test
    void rejectsInvalidFields() throws Exception {
        register(admin, "{\"name\":\"\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("DADOS_INVALIDOS"));
        register(admin, "{\"cityId\":" + uberaba.getId() + "}").andExpect(status().isBadRequest());
    }

    @Test
    void onlyAdminRegistersAndAnonymousIsRefused() throws Exception {
        register(professor, body("Campus Centro", uberaba.getId())).andExpect(status().isForbidden());
        mockMvc.perform(request(HttpMethod.POST, "/campi").contentType(MediaType.APPLICATION_JSON)
                        .content(body("Campus Centro", uberaba.getId())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anyAuthenticatedUserListsCampusesOptionallyByCity() throws Exception {
        register(admin, body("Campus Univerdecidade", uberlandia.getId()));
        register(admin, body("Campus Aeroporto", uberaba.getId()));
        register(admin, body("Campus Centro", uberaba.getId()));

        mockMvc.perform(request(HttpMethod.GET, "/campi").header("Authorization", bearer(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].name").value("Campus Aeroporto"));
        mockMvc.perform(request(HttpMethod.GET, "/campi?cityId=" + uberaba.getId())
                        .header("Authorization", bearer(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].name").value("Campus Centro"));
        mockMvc.perform(request(HttpMethod.GET, "/campi")).andExpect(status().isUnauthorized());
    }

    private static String body(String name, Long cityId) {
        return "{\"name\":\"%s\",\"cityId\":%d}".formatted(name, cityId);
    }

    private ResultActions register(User actor, String body) throws Exception {
        return mockMvc.perform(request(HttpMethod.POST, "/campi")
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
