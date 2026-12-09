package com.marcus.chronos.auth;

import com.marcus.chronos.shared.connector.PasswordHasher;
import com.marcus.chronos.auth.dto.response.TokenResponse;
import com.marcus.chronos.auth.service.SessionService;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SecurityTest {

    private static final String PASSWORD = "senha-secreta";

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private UserRepository repository;
    @Autowired
    private PasswordHasher passwordHasher;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;
    private User admin;
    private User manager;
    private User professor;
    private User student;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        admin = save("SEC-1", UserRole.ADMIN, UserStatus.ATIVO);
        manager = save("SEC-2", UserRole.GESTOR, UserStatus.ATIVO);
        professor = save("SEC-3", UserRole.DOCENTE, UserStatus.ATIVO);
        student = save("SEC-4", UserRole.ESTUDANTE, UserStatus.ATIVO);
    }

    @Test
    void activeUserLogsInAndUsesTheToken() throws Exception {
        String body = login("SEC-1", PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String token = body.split("\"token\":\"")[1].split("\"")[0];

        mockMvc.perform(request(HttpMethod.GET, "/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void givesTheSameAnswerForEveryRefusedLogin() throws Exception {
        save("SEC-5", UserRole.ESTUDANTE, UserStatus.INATIVO);
        save("SEC-6", UserRole.ESTUDANTE, UserStatus.PENDENTE);
        save("SEC-7", UserRole.ESTUDANTE, UserStatus.REJEITADO);

        refused("SEC-1", "senha-errada");
        refused("NAO-EXISTE", PASSWORD);
        refused("SEC-5", PASSWORD);
        refused("SEC-6", PASSWORD);
        refused("SEC-7", PASSWORD);
    }

    @Test
    void deactivationBlocksLoginAndOldTokenUntilReactivation() throws Exception {
        as(professor, HttpMethod.GET, "/users").andExpect(status().isForbidden());

        as(admin, HttpMethod.PATCH, "/users/" + professor.getId() + "/inativar").andExpect(status().isOk());
        refused("SEC-3", PASSWORD);
        as(professor, HttpMethod.GET, "/users").andExpect(status().isUnauthorized());

        as(admin, HttpMethod.PATCH, "/users/" + professor.getId() + "/reativar").andExpect(status().isOk());
        login("SEC-3", PASSWORD).andExpect(status().isOk());
    }

    @Test
    void requiresValidToken() throws Exception {
        mockMvc.perform(request(HttpMethod.GET, "/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("NAO_AUTENTICADO"));
        mockMvc.perform(request(HttpMethod.GET, "/users").header("Authorization", "Bearer invalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void professorAndStudentCannotUseAdministrativeRoutes() throws Exception {
        String user = "/users/" + manager.getId();
        for (User actor : List.of(professor, student)) {
            for (String path : List.of("/users", user)) {
                as(actor, HttpMethod.GET, path).andExpect(status().isForbidden());
            }
            as(actor, HttpMethod.PUT, user).andExpect(status().isForbidden());
            for (String action : List.of("/inativar", "/reativar", "/aprovar", "/rejeitar")) {
                as(actor, HttpMethod.PATCH, user + action).andExpect(status().isForbidden());
            }
            for (String path : List.of("/users/professores", "/users/gestores", "/users/administradores",
                    "/users/estudantes/aprovacao-em-massa")) {
                as(actor, HttpMethod.POST, path).andExpect(status().isForbidden())
                        .andExpect(jsonPath("$.mensagem").value("ACESSO_NEGADO"));
            }
        }
    }

    @Test
    void managerQueriesButCannotEditApproveOrRegister() throws Exception {
        as(manager, HttpMethod.GET, "/users").andExpect(status().isOk());
        as(manager, HttpMethod.PUT, "/users/" + student.getId()).andExpect(status().isForbidden());
        as(manager, HttpMethod.PATCH, "/users/" + student.getId() + "/aprovar").andExpect(status().isForbidden());
        as(manager, HttpMethod.POST, "/users/professores").andExpect(status().isForbidden());
    }

    @Test
    void managerChangesStatusOnlyOfProfessorsAndStudents() throws Exception {
        for (User target : List.of(professor, student)) {
            as(manager, HttpMethod.PATCH, "/users/" + target.getId() + "/inativar").andExpect(status().isOk());
            as(manager, HttpMethod.PATCH, "/users/" + target.getId() + "/reativar").andExpect(status().isOk());
        }
        User otherManager = save("SEC-8", UserRole.GESTOR, UserStatus.ATIVO);
        for (User target : List.of(admin, otherManager, manager)) {
            as(manager, HttpMethod.PATCH, "/users/" + target.getId() + "/inativar")
                    .andExpect(status().isForbidden());
            assertNotEquals(UserStatus.INATIVO, target.getStatus());
        }
    }

    @Test
    void studentRegistrationRequestIsPublic() throws Exception {
        mockMvc.perform(request(HttpMethod.POST, "/users/estudantes/solicitacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ra\":\"SEC-9\",\"name\":\"Ana\",\"email\":\"sec9@teste.com\",\"password\":\"senha-secreta\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void refreshRotatesTheTokenAndReuseClosesTheSession() throws Exception {
        TokenResponse first = sessionService.open(admin.getId());
        String body = refresh(first.refreshToken()).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String second = field(body, "refreshToken");
        assertNotEquals(first.refreshToken(), second);
        withToken(field(body, "token"), HttpMethod.GET, "/users").andExpect(status().isOk());

        refresh(first.refreshToken()).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("REFRESH_TOKEN_INVALIDO"));
        refresh(second).andExpect(status().isUnauthorized());
        withToken(first.token(), HttpMethod.GET, "/users").andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsMalformedRefreshToken() throws Exception {
        refresh("abc").andExpect(status().isUnauthorized());
        refresh("abc.def").andExpect(status().isUnauthorized());
    }

    @Test
    void logoutClosesOnlyTheCurrentSession() throws Exception {
        TokenResponse phone = sessionService.open(admin.getId());
        TokenResponse computer = sessionService.open(admin.getId());

        withToken(phone.token(), HttpMethod.POST, "/auth/logout").andExpect(status().isNoContent());

        withToken(phone.token(), HttpMethod.GET, "/users").andExpect(status().isUnauthorized());
        refresh(phone.refreshToken()).andExpect(status().isUnauthorized());
        withToken(computer.token(), HttpMethod.GET, "/users").andExpect(status().isOk());
        mockMvc.perform(request(HttpMethod.POST, "/auth/logout")).andExpect(status().isUnauthorized());
    }

    @Test
    void reactivationDoesNotBringOldSessionsBack() throws Exception {
        TokenResponse session = sessionService.open(professor.getId());

        as(admin, HttpMethod.PATCH, "/users/" + professor.getId() + "/inativar").andExpect(status().isOk());
        as(admin, HttpMethod.PATCH, "/users/" + professor.getId() + "/reativar").andExpect(status().isOk());

        refresh(session.refreshToken()).andExpect(status().isUnauthorized());
    }

    @Test
    void blocksAfterFiveFailuresUntilTheLockExpires() throws Exception {
        for (String ra : List.of("SEC-1", "NAO-EXISTE")) {
            for (int attempt = 0; attempt < 5; attempt++) {
                refused(ra, "senha-errada");
            }
            login(ra, PASSWORD).andExpect(status().isTooManyRequests())
                    .andExpect(jsonPath("$.mensagem").value("LOGIN_BLOQUEADO"));
        }

        jdbcTemplate.update("UPDATE login_attempt SET locked_until = ? WHERE ra = 'SEC-1'",
                LocalDateTime.now().minusMinutes(1));
        login("SEC-1", PASSWORD).andExpect(status().isOk());
    }

    @Test
    void successfulLoginResetsTheCount() throws Exception {
        for (int round = 0; round < 2; round++) {
            for (int attempt = 0; attempt < 4; attempt++) {
                refused("SEC-1", "senha-errada");
            }
            login("SEC-1", PASSWORD).andExpect(status().isOk());
        }
    }

    private ResultActions refresh(String refreshToken) throws Exception {
        return mockMvc.perform(request(HttpMethod.POST, "/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"%s\"}".formatted(refreshToken)));
    }

    private ResultActions withToken(String token, HttpMethod method, String path) throws Exception {
        return mockMvc.perform(request(method, path).header("Authorization", "Bearer " + token));
    }

    private static String field(String json, String name) {
        return json.split("\"" + name + "\":\"")[1].split("\"")[0];
    }

    private ResultActions login(String ra, String password) throws Exception {
        return mockMvc.perform(request(HttpMethod.POST, "/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"ra\":\"%s\",\"password\":\"%s\"}".formatted(ra, password)));
    }

    private void refused(String ra, String password) throws Exception {
        login(ra, password)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("CREDENCIAIS_INVALIDAS"))
                .andExpect(jsonPath("$.descricao").value("RA ou senha inválidos"));
    }

    private ResultActions as(User actor, HttpMethod method, String path) throws Exception {
        return mockMvc.perform(request(method, path)
                .header("Authorization", "Bearer " + sessionService.open(actor.getId()).token()));
    }

    private User save(String ra, UserRole role, UserStatus status) {
        return repository.save(new User(ra, "Nome", ra + "@teste.com", passwordHasher.hash(PASSWORD), role, status));
    }
}
