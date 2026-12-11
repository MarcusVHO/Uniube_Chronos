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
class ProfessorDisciplineEndpointTest {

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
    private User otherProfessor;
    private Discipline theory;
    private Discipline practice;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        admin = save("VDI-1", UserRole.ADMIN, UserStatus.ATIVO);
        professor = save("VDI-2", UserRole.DOCENTE, UserStatus.ATIVO);
        otherProfessor = save("VDI-3", UserRole.DOCENTE, UserStatus.ATIVO);
        Campus campus = campusRepository.save(new Campus("Aeroporto", cityRepository.save(new City("Uberaba", "MG"))));
        Subject subject = subjectRepository.save(new Subject("Engenharia de Software", "ES101"));
        theory = disciplineRepository.save(new Discipline(subject, campus, DisciplineType.THEORETICAL, "ES101-T"));
        practice = disciplineRepository.save(new Discipline(subject, campus, DisciplineType.PRACTICAL, "ES101-P"));
    }

    @Test
    void adminLinksActiveProfessorToDiscipline() throws Exception {
        link(admin, theory.getId(), professor.getId())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.professorId").value(professor.getId()))
                .andExpect(jsonPath("$.professorName").value("Nome"))
                .andExpect(jsonPath("$.disciplineId").value(theory.getId()));
    }

    @Test
    void allowsManyProfessorsInTheSameDisciplineAndDifferentOnesForTheoryAndPractice() throws Exception {
        link(admin, theory.getId(), professor.getId()).andExpect(status().isCreated());
        link(admin, theory.getId(), otherProfessor.getId()).andExpect(status().isCreated());
        link(admin, practice.getId(), otherProfessor.getId()).andExpect(status().isCreated());
    }

    @Test
    void rejectsRepeatedLink() throws Exception {
        link(admin, theory.getId(), professor.getId()).andExpect(status().isCreated());

        link(admin, theory.getId(), professor.getId())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("VINCULO_JA_CADASTRADO"));
    }

    @Test
    void rejectsUsersThatAreNotActiveProfessors() throws Exception {
        for (User user : new User[]{
                save("VDI-4", UserRole.DOCENTE, UserStatus.INATIVO),
                save("VDI-5", UserRole.ESTUDANTE, UserStatus.ATIVO),
                save("VDI-6", UserRole.GESTOR, UserStatus.ATIVO)}) {
            link(admin, theory.getId(), user.getId())
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.mensagem").value("SITUACAO_INVALIDA"));
        }
    }

    @Test
    void rejectsUnknownDisciplineAndProfessor() throws Exception {
        link(admin, 999999L, professor.getId())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("DISCIPLINA_NAO_ENCONTRADA"));
        link(admin, theory.getId(), 999999L)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("USUARIO_NAO_ENCONTRADO"));
    }

    @Test
    void rejectsMissingProfessorId() throws Exception {
        post(admin, "/disciplinas/" + theory.getId() + "/professores", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("DADOS_INVALIDOS"));
    }

    @Test
    void onlyAdminLinksAndAnonymousIsRefused() throws Exception {
        link(professor, theory.getId(), professor.getId()).andExpect(status().isForbidden());
        mockMvc.perform(request(HttpMethod.POST, "/disciplinas/" + theory.getId() + "/professores")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"professorId\":1}"))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions link(User actor, Long disciplineId, Long professorId) throws Exception {
        return post(actor, "/disciplinas/" + disciplineId + "/professores", "{\"professorId\":" + professorId + "}");
    }

    private ResultActions post(User actor, String path, String body) throws Exception {
        return mockMvc.perform(request(HttpMethod.POST, path)
                .header("Authorization", "Bearer " + sessionService.open(actor.getId()).token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private User save(String ra, UserRole role, UserStatus status) {
        return userRepository.save(new User(ra, "Nome", ra + "@teste.com", passwordHasher.hash("senha-secreta"),
                role, status));
    }
}
