package com.marcus.chronos.auth;

import com.marcus.chronos.auth.dto.response.TokenResponse;
import com.marcus.chronos.auth.entity.PasswordResetToken;
import com.marcus.chronos.auth.repository.PasswordResetTokenRepository;
import com.marcus.chronos.auth.service.SessionService;
import com.marcus.chronos.auth.service.TokenSecrets;
import com.marcus.chronos.shared.connector.EmailSender;
import com.marcus.chronos.shared.connector.PasswordHasher;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PasswordResetEndpointTest {

    private static final String OLD_PASSWORD = "senha-antiga";
    private static final String NEW_PASSWORD = "senha-nova-123";

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordResetTokenRepository tokenRepository;
    @Autowired
    private PasswordHasher passwordHasher;
    @Autowired
    private SessionService sessionService;
    @MockitoBean
    private EmailSender emailSender;

    private MockMvc mockMvc;
    private User user;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        user = save("RST-1", UserStatus.ATIVO);
    }

    @Test
    void resetsPasswordWithTheEmailedLinkAndClosesAllSessions() throws Exception {
        TokenResponse session = sessionService.open(user.getId());

        requestReset("RST-1").andExpect(status().isNoContent());
        String token = emailedToken();
        reset(token, NEW_PASSWORD).andExpect(status().isNoContent());

        login("RST-1", NEW_PASSWORD).andExpect(status().isOk());
        login("RST-1", OLD_PASSWORD).andExpect(status().isUnauthorized());
        refresh(session.refreshToken()).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenWorksOnlyOnce() throws Exception {
        requestReset("RST-1");
        String token = emailedToken();

        reset(token, NEW_PASSWORD).andExpect(status().isNoContent());
        reset(token, "outra-senha-123").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("TOKEN_REDEFINICAO_INVALIDO"));
        login("RST-1", NEW_PASSWORD).andExpect(status().isOk());
    }

    @Test
    void newRequestInvalidatesThePreviousToken() throws Exception {
        requestReset("RST-1");
        String first = emailedToken();
        requestReset("RST-1");

        reset(first, NEW_PASSWORD).andExpect(status().isBadRequest());
    }

    @Test
    void answersTheSameForUnknownAndInactiveRasWithoutSendingEmail() throws Exception {
        save("RST-2", UserStatus.INATIVO);

        requestReset("NAO-EXISTE").andExpect(status().isNoContent());
        requestReset("RST-2").andExpect(status().isNoContent());

        verify(emailSender, never()).send(any(), any(), any());
    }

    @Test
    void emailFailureDoesNotRevealTheRa() throws Exception {
        org.mockito.Mockito.doThrow(new RuntimeException("smtp fora do ar"))
                .when(emailSender).send(any(), any(), any());

        requestReset("RST-1").andExpect(status().isNoContent());
    }

    @Test
    void refusesExpiredWrongAndMalformedTokens() throws Exception {
        UUID id = UUID.randomUUID();
        tokenRepository.save(new PasswordResetToken(id, user.getId(), TokenSecrets.hash("segredo"),
                LocalDateTime.now().minusMinutes(1)));
        UUID validId = UUID.randomUUID();
        tokenRepository.save(new PasswordResetToken(validId, user.getId(), TokenSecrets.hash("segredo"),
                LocalDateTime.now().plusMinutes(10)));

        reset(id + ".segredo", NEW_PASSWORD).andExpect(status().isBadRequest());
        reset(validId + ".errado", NEW_PASSWORD).andExpect(status().isBadRequest());
        reset("sem-ponto", NEW_PASSWORD).andExpect(status().isBadRequest());
        reset("nao-e-uuid.segredo", NEW_PASSWORD).andExpect(status().isBadRequest());
    }

    @Test
    void refusesWeakPassword() throws Exception {
        reset(UUID.randomUUID() + ".segredo", "curta").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("DADOS_INVALIDOS"));
    }

    @Test
    void inactivatedUserCannotUseAnIssuedToken() throws Exception {
        requestReset("RST-1");
        String token = emailedToken();
        user.setStatus(UserStatus.INATIVO);
        userRepository.saveAndFlush(user);

        reset(token, NEW_PASSWORD).andExpect(status().isBadRequest());
    }

    private String emailedToken() {
        ArgumentCaptor<String> text = ArgumentCaptor.forClass(String.class);
        verify(emailSender).send(eq("RST-1@teste.com"), any(), text.capture());
        String link = text.getValue().lines().filter(line -> line.startsWith("http://frontend.test/redefinir-senha?token="))
                .findFirst().orElseThrow();
        assertThat(link).contains("?token=");
        return link.split("token=")[1];
    }

    private ResultActions requestReset(String ra) throws Exception {
        return post("/auth/senha/solicitar", "{\"ra\":\"%s\"}".formatted(ra));
    }

    private ResultActions reset(String token, String newPassword) throws Exception {
        return post("/auth/senha/redefinir", "{\"token\":\"%s\",\"newPassword\":\"%s\"}".formatted(token, newPassword));
    }

    private ResultActions login(String ra, String password) throws Exception {
        return post("/auth/login", "{\"ra\":\"%s\",\"password\":\"%s\"}".formatted(ra, password));
    }

    private ResultActions refresh(String refreshToken) throws Exception {
        return post("/auth/refresh", "{\"refreshToken\":\"%s\"}".formatted(refreshToken));
    }

    private ResultActions post(String path, String body) throws Exception {
        return mockMvc.perform(request(HttpMethod.POST, path).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private User save(String ra, UserStatus status) {
        return userRepository.save(new User(ra, "Nome", ra + "@teste.com", passwordHasher.hash(OLD_PASSWORD),
                UserRole.ESTUDANTE, status));
    }
}
