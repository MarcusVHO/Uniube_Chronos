package com.marcus.chronos.auth.service;

import com.marcus.chronos.auth.dto.response.TokenResponse;
import com.marcus.chronos.auth.entity.AuthSession;
import com.marcus.chronos.auth.repository.AuthSessionRepository;
import com.marcus.chronos.shared.connector.TokenIssuer;
import com.marcus.chronos.shared.exception.auth.InvalidRefreshTokenException;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

/** O refresh token tem o formato "idDaSessão.segredo"; no banco fica apenas o hash do segredo. */
@Slf4j
@Service
public class SessionService {

    private final SecureRandom random = new SecureRandom();
    private final AuthSessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final TokenIssuer tokenIssuer;
    private final Duration refreshExpiration;

    public SessionService(AuthSessionRepository sessionRepository, UserRepository userRepository,
                          TokenIssuer tokenIssuer,
                          @Value("${chronos.security.jwt.refresh-expiration}") Duration refreshExpiration) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.tokenIssuer = tokenIssuer;
        this.refreshExpiration = refreshExpiration;
    }

    @Transactional
    public TokenResponse open(Long userId) {
        String secret = newSecret();
        UUID id = UUID.randomUUID();
        sessionRepository.save(new AuthSession(id, userId, hash(secret), LocalDateTime.now().plus(refreshExpiration)));
        return response(userId, id, secret);
    }

    // noRollbackFor: o encerramento por reuso precisa ser gravado mesmo respondendo erro
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public TokenResponse refresh(String refreshToken) {
        String[] parts = refreshToken.split("\\.", 2);
        if (parts.length != 2) {
            throw new InvalidRefreshTokenException();
        }
        AuthSession session = sessionRepository.findForUpdate(parseId(parts[0]))
                .filter(AuthSession::isActive)
                .orElseThrow(InvalidRefreshTokenException::new);
        if (!session.getTokenHash().equals(hash(parts[1]))) {
            session.revoke();
            log.warn("Refresh token reutilizado; sessão encerrada (usuário id {})", session.getUserId());
            throw new InvalidRefreshTokenException();
        }
        userRepository.findById(session.getUserId())
                .filter(user -> user.getStatus() == UserStatus.ATIVO)
                .orElseThrow(InvalidRefreshTokenException::new);
        String secret = newSecret();
        session.rotate(hash(secret), LocalDateTime.now().plus(refreshExpiration));
        return response(session.getUserId(), session.getId(), secret);
    }

    @Transactional
    public void close(UUID sessionId) {
        sessionRepository.findById(sessionId).ifPresent(AuthSession::revoke);
    }

    @Transactional
    public void closeAll(Long userId) {
        sessionRepository.findByUserIdAndRevokedAtIsNull(userId).forEach(AuthSession::revoke);
    }

    private TokenResponse response(Long userId, UUID sessionId, String secret) {
        TokenIssuer.Token token = tokenIssuer.issue(userId, sessionId);
        return new TokenResponse(token.value(), "Bearer", token.expiresIn().toSeconds(), sessionId + "." + secret);
    }

    private String newSecret() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static UUID parseId(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException ex) {
            throw new InvalidRefreshTokenException();
        }
    }

    private static String hash(String secret) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(secret.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
