package com.marcus.chronos.auth.service;

import com.marcus.chronos.auth.entity.PasswordResetToken;
import com.marcus.chronos.auth.repository.PasswordResetTokenRepository;
import com.marcus.chronos.shared.connector.PasswordHasher;
import com.marcus.chronos.shared.exception.auth.InvalidPasswordResetTokenException;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ResetPasswordService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final SessionService sessionService;
    private final LoginAttemptService loginAttemptService;

    @Transactional
    public void reset(String token, String newPassword) {
        String[] parts = token.split("\\.", 2);
        if (parts.length != 2) {
            throw new InvalidPasswordResetTokenException();
        }
        PasswordResetToken resetToken = tokenRepository.findForUpdate(parseId(parts[0]))
                .filter(PasswordResetToken::isUsable)
                .filter(found -> found.getTokenHash().equals(TokenSecrets.hash(parts[1])))
                .orElseThrow(InvalidPasswordResetTokenException::new);
        User user = userRepository.findById(resetToken.getUserId())
                .filter(found -> found.getStatus() == UserStatus.ATIVO)
                .orElseThrow(InvalidPasswordResetTokenException::new);
        user.setPasswordHash(passwordHasher.hash(newPassword));
        resetToken.markUsed();
        sessionService.closeAll(user.getId());
        loginAttemptService.reset(user.getRa());
    }

    private static UUID parseId(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException ex) {
            throw new InvalidPasswordResetTokenException();
        }
    }
}
