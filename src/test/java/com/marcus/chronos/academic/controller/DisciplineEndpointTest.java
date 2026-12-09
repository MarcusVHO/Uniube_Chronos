package com.marcus.chronos.academic.controller;

import com.marcus.chronos.academic.entity.Campus;
import com.marcus.chronos.academic.entity.City;
import com.marcus.chronos.academic.entity.Subject;
import com.marcus.chronos.academic.repository.CampusRepository;
import com.marcus.chronos.academic.repository.CityRepository;
import com.marcus.chronos.academic.repository.SubjectRepository;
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
class DisciplineEndpointTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CityRepository cityRepository;
    @Autowired
    private CampusRepository campusRepository;
    @Autowired
    private SubjectRepository subjectRepository;
    @Autowired
    private PasswordHasher passwordHasher;
    @Autowired
    private SessionService sessionService;

    private MockMvc mockMvc;
    private User admin;
    private User professor;
    private Campus aeroporto;
    private Campus centro;
    private Subject software;
    private Subject redes;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        admin = save("DIS-1", UserRole.ADMIN);
        professor = save("DIS-2", UserRole.DOCENTE);
        City city = cityRepository.save(new City("Uberaba", "MG"));
        aeroporto = campusRepository.save(new Campus("Aeroporto", city));
        centro = campusRepository.save(new Campus("Centro", city));
        software = subjectRepository.save(new Subject("Engenharia de Software", "ES101"));
        redes = subjectRepository.save(new Subject("Redes", "RD101"));
    }

    @Test
    void adminRegistersTheoreticalAndPracticalDisciplineOfTheSameSubject() throws Exception {
        register(admin, body(software.getId(), aeroporto.getId(), "THEORETICAL", " es101-t "))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.code").value("ES101-T"))
                .andExpect(jsonPath("$.type").value("THEORETICAL"))
                .andExpect(jsonPath("$.subjectId").value(software.getId()))
                .andExpect(jsonPath("$.subjectName").value("Engenharia de Software"))
                .andExpect(jsonPath("$.campusId").value(aeroporto.getId()));
        register(admin, body(software.getId(), aeroporto.getId(), "PRACTICAL", "ES101-P"))
                .andExpect(status().isCreated());
    }

    @Test
    void rejectsRepeatedSubjectCampusAndTypeButAcceptsAnotherCampus() throws Exception {
        register(admin, body(software.getId(), aeroporto.getId(), "THEORETICAL", "ES101-T"))
                .andExpect(status().isCreated());

        register(admin, body(software.getId(), aeroporto.getId(), "THEORETICAL", "OUTRO"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("DISCIPLINA_JA_CADASTRADA"));
        register(admin, body(software.getId(), centro.getId(), "THEORETICAL", "ES101-T"))
                .andExpect(status().isCreated());
    }

    @Test
    void rejectsUnknownSubjectAndCampus() throws Exception {
        register(admin, body(999999L, aeroporto.getId(), "THEORETICAL", "X1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("MATERIA_NAO_ENCONTRADA"));
        register(admin, body(software.getId(), 999999L, "THEORETICAL", "X1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("CAMPUS_NAO_ENCONTRADO"));
    }

    @Test
    void rejectsInvalidFields() throws Exception {
        register(admin, "{\"code\":\"\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("DADOS_INVALIDOS"));
        register(admin, body(software.getId(), aeroporto.getId(), "OUTRO", "X1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void onlyAdminRegistersAndAnonymousIsRefused() throws Exception {
        String body = body(software.getId(), aeroporto.getId(), "THEORETICAL", "ES101-T");

        register(professor, body).andExpect(status().isForbidden());
        mockMvc.perform(request(HttpMethod.POST, "/disciplinas").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anyAuthenticatedUserListsDisciplinesOptionallyByCampus() throws Exception {
        register(admin, body(software.getId(), aeroporto.getId(), "PRACTICAL", "ES101-P"));
        register(admin, body(software.getId(), aeroporto.getId(), "THEORETICAL", "ES101-T"));
        register(admin, body(redes.getId(), aeroporto.getId(), "THEORETICAL", "RD101-T"));
        register(admin, body(redes.getId(), centro.getId(), "THEORETICAL", "RD101-T"));

        mockMvc.perform(request(HttpMethod.GET, "/disciplinas").header("Authorization", bearer(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
        mockMvc.perform(request(HttpMethod.GET, "/disciplinas?campusId=" + aeroporto.getId())
                        .header("Authorization", bearer(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].subjectName").value("Engenharia de Software"))
                .andExpect(jsonPath("$[0].type").value("PRACTICAL"))
                .andExpect(jsonPath("$[1].type").value("THEORETICAL"))
                .andExpect(jsonPath("$[2].subjectName").value("Redes"));
        mockMvc.perform(request(HttpMethod.GET, "/disciplinas")).andExpect(status().isUnauthorized());
    }

    private static String body(Long subjectId, Long campusId, String type, String code) {
        return "{\"subjectId\":%d,\"campusId\":%d,\"type\":\"%s\",\"code\":\"%s\"}"
                .formatted(subjectId, campusId, type, code);
    }

    private ResultActions register(User actor, String body) throws Exception {
        return mockMvc.perform(request(HttpMethod.POST, "/disciplinas")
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
