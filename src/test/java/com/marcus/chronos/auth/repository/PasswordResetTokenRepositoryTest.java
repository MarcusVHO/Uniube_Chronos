package com.marcus.chronos.auth.repository;

import com.marcus.chronos.auth.entity.PasswordResetToken;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PasswordResetTokenRepositoryTest {

    @Autowired
    private PasswordResetTokenRepository repository;

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        user = userRepository.saveAndFlush(
                new User("5188888", "Usuário", "token@teste.com", "hash", UserRole.ESTUDANTE, UserStatus.ATIVO));
    }

    @Test
    void savesAndFindsTokenForUpdate() {
        UUID id = UUID.randomUUID();
        repository.saveAndFlush(new PasswordResetToken(id, user.getId(), "hash", LocalDateTime.now().plusMinutes(30)));

        PasswordResetToken found = repository.findForUpdate(id).orElseThrow();

        assertEquals(user.getId(), found.getUserId());
        assertTrue(found.isUsable());
    }

    @Test
    void usedOrExpiredTokenIsNotUsable() {
        PasswordResetToken used = new PasswordResetToken(UUID.randomUUID(), user.getId(), "a", LocalDateTime.now().plusMinutes(30));
        used.markUsed();
        PasswordResetToken expired = new PasswordResetToken(UUID.randomUUID(), user.getId(), "b", LocalDateTime.now().minusMinutes(1));

        assertFalse(used.isUsable());
        assertFalse(expired.isUsable());
    }

    @Test
    void listsOnlyUnusedTokensOfUser() {
        PasswordResetToken used = new PasswordResetToken(UUID.randomUUID(), user.getId(), "a", LocalDateTime.now().plusMinutes(30));
        used.markUsed();
        PasswordResetToken open = new PasswordResetToken(UUID.randomUUID(), user.getId(), "b", LocalDateTime.now().plusMinutes(30));
        repository.saveAllAndFlush(java.util.List.of(used, open));

        assertEquals(1, repository.findByUserIdAndUsedAtIsNull(user.getId()).size());
    }
}
