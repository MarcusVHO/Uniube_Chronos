package com.marcus.chronos.auth.service;

import com.marcus.chronos.auth.dto.request.LoginRequest;
import com.marcus.chronos.auth.dto.response.TokenResponse;
import com.marcus.chronos.shared.connector.PasswordHasher;
import com.marcus.chronos.shared.exception.auth.InvalidCredentialsException;
import com.marcus.chronos.shared.exception.auth.LoginBlockedException;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final SessionService sessionService;
    private final LoginAttemptService loginAttemptService;
    private final String unknownUserHash;

    public LoginService(UserRepository userRepository, PasswordHasher passwordHasher,
                        SessionService sessionService, LoginAttemptService loginAttemptService) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.sessionService = sessionService;
        this.loginAttemptService = loginAttemptService;
        this.unknownUserHash = passwordHasher.hash(UUID.randomUUID().toString());
    }

    public TokenResponse login(LoginRequest request) {
        String ra = request.ra().strip();
        if (!loginAttemptService.tryAcquire(ra)) {
            throw new LoginBlockedException();
        }
        User user = userRepository.findByRa(ra).orElse(null);
        // A senha é conferida mesmo sem usuário, para o tempo de resposta não revelar quem tem cadastro
        boolean passwordMatches = passwordHasher.matches(request.password(),
                user == null ? unknownUserHash : user.getPasswordHash());
        if (user == null || !passwordMatches || user.getStatus() != UserStatus.ATIVO) {
            // Sem o RA no log (DP-LOG-003)
            log.warn("Tentativa de login malsucedida (usuário id {})", user == null ? "desconhecido" : user.getId());
            throw new InvalidCredentialsException();
        }
        loginAttemptService.reset(ra);
        return sessionService.open(user.getId());
    }
}
