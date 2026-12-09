package com.marcus.chronos.auth.service;

import com.marcus.chronos.auth.dto.request.LoginRequest;
import com.marcus.chronos.auth.dto.response.TokenResponse;
import com.marcus.chronos.shared.connector.PasswordHasher;
import com.marcus.chronos.shared.connector.TokenIssuer;
import com.marcus.chronos.shared.exception.auth.InvalidCredentialsException;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenIssuer tokenIssuer;
    private final String unknownUserHash;

    public LoginService(UserRepository userRepository, PasswordHasher passwordHasher, TokenIssuer tokenIssuer) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.tokenIssuer = tokenIssuer;
        this.unknownUserHash = passwordHasher.hash(UUID.randomUUID().toString());
    }

    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByRa(request.ra().strip()).orElse(null);
        // A senha é conferida mesmo sem usuário, para o tempo de resposta não revelar quem tem cadastro
        boolean passwordMatches = passwordHasher.matches(request.password(),
                user == null ? unknownUserHash : user.getPasswordHash());
        if (user == null || !passwordMatches || user.getStatus() != UserStatus.ATIVO) {
            throw new InvalidCredentialsException();
        }
        TokenIssuer.Token token = tokenIssuer.issue(user.getId());
        return new TokenResponse(token.value(), "Bearer", token.expiresIn().toSeconds());
    }
}
