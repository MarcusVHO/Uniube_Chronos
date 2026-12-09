package com.marcus.chronos.academic.controller;

import com.marcus.chronos.academic.entity.Campus;
import com.marcus.chronos.academic.entity.City;
import com.marcus.chronos.academic.entity.Discipline;
import com.marcus.chronos.academic.entity.Subject;
import com.marcus.chronos.academic.enums.DisciplineType;
import com.marcus.chronos.academic.repository.CampusRepository;
import com.marcus.chronos.academic.repository.CityRepository;
import com.marcus.chronos.academic.repository.DisciplineRepository;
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
class SchoolClassEndpointTest {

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
    private DisciplineRepository disciplineRepository;
    @Autowired
    private PasswordHasher passwordHasher;
    @Autowired
    private SessionService sessionService;

    private MockMvc mockMvc;
    private User admin;
    private User professor;
    private City city;
    private Campus aeroporto;
    private Campus centro;
    private Discipline software;
    private Discipline redes;
    private Discipline softwareCentro;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        admin = save("TUR-1", UserRole.ADMIN);
        professor = save("TUR-2", UserRole.DOCENTE);
        city = cityRepository.save(new City("Uberaba", "MG"));
        aeroporto = campusRepository.save(new Campus("Aeroporto", city));
        centro = campusRepository.save(new Campus("Centro", city));
        Subject softwareSubject = subjectRepository.save(new Subject("Engenharia de Software", "ES101"));
        Subject redesSubject = subjectRepository.save(new Subject("Redes", "RD101"));
        software = disciplineRepository.save(new Discipline(softwareSubject, aeroporto, DisciplineType.THEORETICAL, "ES101-T"));
        redes = disciplineRepository.save(new Discipline(redesSubject, aeroporto, DisciplineType.THEORETICAL, "RD101-T"));
        softwareCentro = disciplineRepository.save(new Discipline(softwareSubject, centro, DisciplineType.THEORETICAL, "ES101-T"));
    }

    @Test
    void adminRegistersClassInheritingCampusAndCity() throws Exception {
        register(admin, body(software.getId(), " a ", "2026.2", "EVENING"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.code").value("A"))
                .andExpect(jsonPath("$.period").value("2026.2"))
                .andExpect(jsonPath("$.shift").value("EVENING"))
                .andExpect(jsonPath("$.disciplineId").value(software.getId()))
                .andExpect(jsonPath("$.subjectName").value("Engenharia de Software"))
                .andExpect(jsonPath("$.disciplineType").value("THEORETICAL"))
                .andExpect(jsonPath("$.campusId").value(aeroporto.getId()))
                .andExpect(jsonPath("$.cityId").value(city.getId()));
    }

    @Test
    void rejectsRepeatedCodeAndPeriodInTheSameDisciplineOnly() throws Exception {
        register(admin, body(software.getId(), "A", "2026.2", "MORNING")).andExpect(status().isCreated());

        register(admin, body(software.getId(), "a", "2026.2", "EVENING"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("TURMA_JA_CADASTRADA"));
        register(admin, body(software.getId(), "A", "2027.1", "MORNING")).andExpect(status().isCreated());
        register(admin, body(redes.getId(), "A", "2026.2", "MORNING")).andExpect(status().isCreated());
    }

    @Test
    void rejectsUnknownDiscipline() throws Exception {
        register(admin, body(999999L, "A", "2026.2", "MORNING"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("DISCIPLINA_NAO_ENCONTRADA"));
    }

    @Test
    void rejectsInvalidFields() throws Exception {
        register(admin, "{\"code\":\"\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("DADOS_INVALIDOS"));
        for (String period : new String[]{"2026", "2026.3", "26.1", "2026-1"}) {
            register(admin, body(software.getId(), "A", period, "MORNING")).andExpect(status().isBadRequest());
        }
        register(admin, body(software.getId(), "A", "2026.2", "NIGHT")).andExpect(status().isBadRequest());
    }

    @Test
    void onlyAdminRegistersAndAnonymousIsRefused() throws Exception {
        String body = body(software.getId(), "A", "2026.2", "MORNING");

        register(professor, body).andExpect(status().isForbidden());
        mockMvc.perform(request(HttpMethod.POST, "/turmas").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anyAuthenticatedUserListsClassesFilteredByDisciplineAndCampus() throws Exception {
        register(admin, body(software.getId(), "B", "2026.2", "MORNING"));
        register(admin, body(software.getId(), "A", "2026.2", "MORNING"));
        register(admin, body(software.getId(), "A", "2027.1", "MORNING"));
        register(admin, body(redes.getId(), "A", "2026.2", "EVENING"));
        register(admin, body(softwareCentro.getId(), "A", "2026.2", "EVENING"));

        mockMvc.perform(request(HttpMethod.GET, "/turmas").header("Authorization", bearer(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
        mockMvc.perform(request(HttpMethod.GET, "/turmas?campusId=" + aeroporto.getId())
                        .header("Authorization", bearer(professor)))
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].subjectName").value("Engenharia de Software"))
                .andExpect(jsonPath("$[0].period").value("2027.1"))
                .andExpect(jsonPath("$[1].code").value("A"))
                .andExpect(jsonPath("$[2].code").value("B"))
                .andExpect(jsonPath("$[3].subjectName").value("Redes"));
        mockMvc.perform(request(HttpMethod.GET, "/turmas?disciplineId=" + software.getId() + "&campusId=" + centro.getId())
                        .header("Authorization", bearer(professor)))
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(request(HttpMethod.GET, "/turmas?disciplineId=" + redes.getId())
                        .header("Authorization", bearer(professor)))
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(request(HttpMethod.GET, "/turmas")).andExpect(status().isUnauthorized());
    }

    private static String body(Long disciplineId, String code, String period, String shift) {
        return "{\"disciplineId\":%d,\"code\":\"%s\",\"period\":\"%s\",\"shift\":\"%s\"}"
                .formatted(disciplineId, code, period, shift);
    }

    private ResultActions register(User actor, String body) throws Exception {
        return mockMvc.perform(request(HttpMethod.POST, "/turmas")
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
