package com.marcus.chronos.academic.controller;

import com.marcus.chronos.academic.entity.Campus;
import com.marcus.chronos.academic.entity.City;
import com.marcus.chronos.academic.entity.Discipline;
import com.marcus.chronos.academic.entity.ProfessorDiscipline;
import com.marcus.chronos.academic.entity.SchoolClass;
import com.marcus.chronos.academic.entity.Subject;
import com.marcus.chronos.academic.enums.DisciplineType;
import com.marcus.chronos.academic.enums.Shift;
import com.marcus.chronos.academic.repository.CampusRepository;
import com.marcus.chronos.academic.repository.CityRepository;
import com.marcus.chronos.academic.repository.DisciplineRepository;
import com.marcus.chronos.academic.repository.ProfessorDisciplineRepository;
import com.marcus.chronos.academic.repository.SchoolClassRepository;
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
class ProfessorClassEndpointTest {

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
    private SchoolClassRepository schoolClassRepository;
    @Autowired
    private ProfessorDisciplineRepository professorDisciplineRepository;
    @Autowired
    private PasswordHasher passwordHasher;
    @Autowired
    private SessionService sessionService;

    private MockMvc mockMvc;
    private User admin;
    private User professor;
    private User otherProfessor;
    private User unlinkedProfessor;
    private SchoolClass schoolClass;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        admin = save("DEL-1", UserRole.ADMIN, UserStatus.ATIVO);
        professor = save("DEL-2", UserRole.DOCENTE, UserStatus.ATIVO);
        otherProfessor = save("DEL-3", UserRole.DOCENTE, UserStatus.ATIVO);
        unlinkedProfessor = save("DEL-4", UserRole.DOCENTE, UserStatus.ATIVO);
        Campus campus = campusRepository.save(new Campus("Aeroporto", cityRepository.save(new City("Uberaba", "MG"))));
        Subject subject = subjectRepository.save(new Subject("Engenharia de Software", "ES101"));
        Discipline discipline = disciplineRepository.save(
                new Discipline(subject, campus, DisciplineType.THEORETICAL, "ES101-T"));
        schoolClass = schoolClassRepository.save(new SchoolClass(discipline, "A", "2026.2", Shift.EVENING));
        professorDisciplineRepository.save(new ProfessorDiscipline(professor.getId(), discipline));
        professorDisciplineRepository.save(new ProfessorDiscipline(otherProfessor.getId(), discipline));
    }

    @Test
    void adminAssignsClassToProfessorLinkedToItsDiscipline() throws Exception {
        assign(admin, schoolClass.getId(), professor.getId())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.professorId").value(professor.getId()))
                .andExpect(jsonPath("$.professorName").value("Nome"))
                .andExpect(jsonPath("$.schoolClassId").value(schoolClass.getId()));
    }

    @Test
    void allowsManyProfessorsInTheSameClass() throws Exception {
        assign(admin, schoolClass.getId(), professor.getId()).andExpect(status().isCreated());
        assign(admin, schoolClass.getId(), otherProfessor.getId()).andExpect(status().isCreated());
    }

    @Test
    void rejectsRepeatedAssignment() throws Exception {
        assign(admin, schoolClass.getId(), professor.getId()).andExpect(status().isCreated());

        assign(admin, schoolClass.getId(), professor.getId())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("VINCULO_JA_CADASTRADO"));
    }

    @Test
    void rejectsProfessorNotLinkedToTheClassDiscipline() throws Exception {
        assign(admin, schoolClass.getId(), unlinkedProfessor.getId())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("PROFESSOR_SEM_VINCULO_COM_DISCIPLINA"));
    }

    @Test
    void rejectsUsersThatAreNotActiveProfessors() throws Exception {
        for (User user : new User[]{
                save("DEL-5", UserRole.DOCENTE, UserStatus.INATIVO),
                save("DEL-6", UserRole.ESTUDANTE, UserStatus.ATIVO)}) {
            assign(admin, schoolClass.getId(), user.getId())
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.mensagem").value("SITUACAO_INVALIDA"));
        }
    }

    @Test
    void rejectsUnknownClassAndProfessor() throws Exception {
        assign(admin, 999999L, professor.getId())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("TURMA_NAO_ENCONTRADA"));
        assign(admin, schoolClass.getId(), 999999L)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("USUARIO_NAO_ENCONTRADO"));
    }

    @Test
    void rejectsMissingProfessorId() throws Exception {
        post(admin, "/turmas/" + schoolClass.getId() + "/professores", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("DADOS_INVALIDOS"));
    }

    @Test
    void onlyAdminAssignsAndAnonymousIsRefused() throws Exception {
        assign(professor, schoolClass.getId(), professor.getId()).andExpect(status().isForbidden());
        mockMvc.perform(request(HttpMethod.POST, "/turmas/" + schoolClass.getId() + "/professores")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"professorId\":1}"))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions assign(User actor, Long classId, Long professorId) throws Exception {
        return post(actor, "/turmas/" + classId + "/professores", "{\"professorId\":" + professorId + "}");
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
