package com.marcus.chronos.enrollment.controller;

import com.marcus.chronos.academic.entity.Campus;
import com.marcus.chronos.academic.entity.City;
import com.marcus.chronos.academic.entity.Discipline;
import com.marcus.chronos.academic.entity.SchoolClass;
import com.marcus.chronos.academic.entity.Subject;
import com.marcus.chronos.academic.enums.DisciplineType;
import com.marcus.chronos.academic.enums.Shift;
import com.marcus.chronos.academic.repository.CampusRepository;
import com.marcus.chronos.academic.repository.CityRepository;
import com.marcus.chronos.academic.repository.DisciplineRepository;
import com.marcus.chronos.academic.repository.SchoolClassRepository;
import com.marcus.chronos.academic.repository.SubjectRepository;
import com.marcus.chronos.auth.service.SessionService;
import com.marcus.chronos.enrollment.enums.EnrollmentStatus;
import com.marcus.chronos.enrollment.repository.ClassEnrollmentRepository;
import com.marcus.chronos.shared.connector.PasswordHasher;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EnrollmentEndpointTest {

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
    private ClassEnrollmentRepository enrollmentRepository;
    @Autowired
    private PasswordHasher passwordHasher;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private EntityManager entityManager;

    private MockMvc mockMvc;
    private User student;
    private User otherStudent;
    private User professor;
    private SchoolClass uberabaClass;
    private SchoolClass uberlandiaClass;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        student = save("ACO-1", UserRole.ESTUDANTE);
        otherStudent = save("ACO-2", UserRole.ESTUDANTE);
        professor = save("ACO-3", UserRole.DOCENTE);
        Subject software = subjectRepository.save(new Subject("Engenharia de Software", "ES101"));
        Subject redes = subjectRepository.save(new Subject("Redes", "RD101"));
        Campus uberaba = campusRepository.save(new Campus("Aeroporto", cityRepository.save(new City("Uberaba", "MG"))));
        Campus uberlandia = campusRepository.save(new Campus("Centro", cityRepository.save(new City("Uberlândia", "MG"))));
        uberabaClass = schoolClassRepository.save(new SchoolClass(
                disciplineRepository.save(new Discipline(software, uberaba, DisciplineType.THEORETICAL, "ES101-T")),
                "A", "2026.2", Shift.EVENING));
        uberlandiaClass = schoolClassRepository.save(new SchoolClass(
                disciplineRepository.save(new Discipline(redes, uberlandia, DisciplineType.PRACTICAL, "RD101-P")),
                "B", "2026.2", Shift.MORNING));
    }

    @Test
    void studentRequestsEnrollmentAsPendingRequest() throws Exception {
        requestEnrollment(student, uberabaClass.getId())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.origin").value("REQUEST"))
                .andExpect(jsonPath("$.requestedAt").isNotEmpty())
                .andExpect(jsonPath("$.respondedAt").doesNotExist())
                .andExpect(jsonPath("$.schoolClassId").value(uberabaClass.getId()))
                .andExpect(jsonPath("$.classCode").value("A"))
                .andExpect(jsonPath("$.period").value("2026.2"))
                .andExpect(jsonPath("$.shift").value("EVENING"))
                .andExpect(jsonPath("$.subjectName").value("Engenharia de Software"))
                .andExpect(jsonPath("$.disciplineType").value("THEORETICAL"))
                .andExpect(jsonPath("$.campusId").value(uberabaClass.getDiscipline().getCampus().getId()));
    }

    @Test
    void allowsClassesFromDifferentCampusesAndCities() throws Exception {
        requestEnrollment(student, uberabaClass.getId()).andExpect(status().isCreated());
        requestEnrollment(student, uberlandiaClass.getId()).andExpect(status().isCreated());
    }

    @Test
    void rejectsRepeatedRequestWhilePendingOrApproved() throws Exception {
        requestEnrollment(student, uberabaClass.getId()).andExpect(status().isCreated());
        requestEnrollment(student, uberabaClass.getId())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("ACOMPANHAMENTO_JA_SOLICITADO"));

        setStatus(enrollmentRepository.findAll().getFirst().getId(), EnrollmentStatus.APPROVED, null);
        requestEnrollment(student, uberabaClass.getId()).andExpect(status().isConflict());
    }

    @Test
    void resendsRejectedOrCanceledRequestOnTheSameRecord() throws Exception {
        requestEnrollment(student, uberabaClass.getId()).andExpect(status().isCreated());
        Long id = enrollmentRepository.findAll().getFirst().getId();

        for (EnrollmentStatus status : new EnrollmentStatus[]{EnrollmentStatus.REJECTED, EnrollmentStatus.CANCELED}) {
            setStatus(id, status, "Não é desta turma");

            requestEnrollment(student, uberabaClass.getId())
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.status").value("PENDING"))
                    .andExpect(jsonPath("$.rejectionReason").doesNotExist());
        }
        assertEquals(1, enrollmentRepository.count());
    }

    @Test
    void rejectsUnknownClassAndMissingField() throws Exception {
        requestEnrollment(student, 999999L)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("TURMA_NAO_ENCONTRADA"));
        send(student, HttpMethod.POST, "/acompanhamentos", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("DADOS_INVALIDOS"));
    }

    @Test
    void studentListsOnlyOwnEnrollmentsNewestFirstWithOptionalStatusFilter() throws Exception {
        requestEnrollment(student, uberabaClass.getId());
        requestEnrollment(student, uberlandiaClass.getId());
        requestEnrollment(otherStudent, uberabaClass.getId());
        Long first = enrollmentRepository.findByStudentIdAndSchoolClassId(student.getId(), uberabaClass.getId())
                .orElseThrow().getId();
        setStatus(first, EnrollmentStatus.APPROVED, null);

        send(student, HttpMethod.GET, "/acompanhamentos", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].schoolClassId").value(uberlandiaClass.getId()));
        send(student, HttpMethod.GET, "/acompanhamentos?status=APPROVED", null)
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].schoolClassId").value(uberabaClass.getId()));
        send(otherStudent, HttpMethod.GET, "/acompanhamentos", null)
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void onlyStudentsUseTheEndpointsAndAnonymousIsRefused() throws Exception {
        requestEnrollment(professor, uberabaClass.getId()).andExpect(status().isForbidden());
        send(professor, HttpMethod.GET, "/acompanhamentos", null).andExpect(status().isForbidden());
        mockMvc.perform(request(HttpMethod.GET, "/acompanhamentos")).andExpect(status().isUnauthorized());
        mockMvc.perform(request(HttpMethod.POST, "/acompanhamentos").contentType(MediaType.APPLICATION_JSON)
                .content("{\"schoolClassId\":1}")).andExpect(status().isUnauthorized());
    }

    @Test
    void studentCancelsPendingAndApprovedEnrollments() throws Exception {
        Long pending = enrollmentIdOf(student, uberabaClass);
        Long approved = enrollmentIdOf(student, uberlandiaClass);
        setStatus(approved, EnrollmentStatus.APPROVED, null);

        send(student, HttpMethod.PATCH, "/acompanhamentos/" + pending + "/cancelar", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(pending))
                .andExpect(jsonPath("$.status").value("CANCELED"));
        send(student, HttpMethod.PATCH, "/acompanhamentos/" + approved + "/cancelar", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELED"));
        send(student, HttpMethod.GET, "/acompanhamentos?status=CANCELED", null)
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void canceledEnrollmentCanBeRequestedAgain() throws Exception {
        Long id = enrollmentIdOf(student, uberabaClass);
        send(student, HttpMethod.PATCH, "/acompanhamentos/" + id + "/cancelar", null).andExpect(status().isOk());

        requestEnrollment(student, uberabaClass.getId())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void rejectsCancelingRejectedOrAlreadyCanceledEnrollment() throws Exception {
        Long id = enrollmentIdOf(student, uberabaClass);

        setStatus(id, EnrollmentStatus.REJECTED, "Não é desta turma");
        send(student, HttpMethod.PATCH, "/acompanhamentos/" + id + "/cancelar", null)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("SITUACAO_INVALIDA"));
        setStatus(id, EnrollmentStatus.CANCELED, null);
        send(student, HttpMethod.PATCH, "/acompanhamentos/" + id + "/cancelar", null)
                .andExpect(status().isConflict());
    }

    @Test
    void studentCannotCancelAnotherStudentsEnrollmentOrAnUnknownOne() throws Exception {
        Long id = enrollmentIdOf(student, uberabaClass);

        send(otherStudent, HttpMethod.PATCH, "/acompanhamentos/" + id + "/cancelar", null)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("ACOMPANHAMENTO_NAO_ENCONTRADO"));
        send(student, HttpMethod.PATCH, "/acompanhamentos/999999/cancelar", null)
                .andExpect(status().isNotFound());
        send(student, HttpMethod.GET, "/acompanhamentos?status=PENDING", null)
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void onlyStudentsCancelAndAnonymousIsRefused() throws Exception {
        Long id = enrollmentIdOf(student, uberabaClass);

        send(professor, HttpMethod.PATCH, "/acompanhamentos/" + id + "/cancelar", null)
                .andExpect(status().isForbidden());
        mockMvc.perform(request(HttpMethod.PATCH, "/acompanhamentos/" + id + "/cancelar"))
                .andExpect(status().isUnauthorized());
    }

    private Long enrollmentIdOf(User actor, SchoolClass schoolClass) throws Exception {
        requestEnrollment(actor, schoolClass.getId()).andExpect(status().isCreated());
        return enrollmentRepository.findByStudentIdAndSchoolClassId(actor.getId(), schoolClass.getId())
                .orElseThrow().getId();
    }

    private ResultActions requestEnrollment(User actor, Long schoolClassId) throws Exception {
        return send(actor, HttpMethod.POST, "/acompanhamentos", "{\"schoolClassId\":" + schoolClassId + "}");
    }

    private ResultActions send(User actor, HttpMethod method, String path, String body) throws Exception {
        var builder = request(method, path)
                .header("Authorization", "Bearer " + sessionService.open(actor.getId()).token());
        if (body != null) {
            builder.contentType(MediaType.APPLICATION_JSON).content(body);
        }
        return mockMvc.perform(builder);
    }

    // A entidade não expõe setters de status; a resposta de aprovação é de outra story
    private void setStatus(Long id, EnrollmentStatus status, String reason) {
        entityManager.flush();
        jdbcTemplate.update("UPDATE class_enrollment SET status = ?, rejection_reason = ? WHERE id = ?",
                status.name(), reason, id);
        entityManager.clear();
    }

    private User save(String ra, UserRole role) {
        return userRepository.save(new User(ra, "Nome", ra + "@teste.com", passwordHasher.hash("senha-secreta"),
                role, UserStatus.ATIVO));
    }
}
