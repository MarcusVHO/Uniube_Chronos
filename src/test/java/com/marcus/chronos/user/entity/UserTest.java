package com.marcus.chronos.user.entity;

import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserTest {

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsAndReadsAllFields() {
        User admin = new User("Admin", "admin@teste.com", "hash", UserRole.ADMIN, UserStatus.ATIVO);
        entityManager.persist(admin);

        User student = new User("Estudante", "estudante@teste.com", "hash", UserRole.ESTUDANTE, UserStatus.REJEITADO);
        student.setRa("5100000");
        student.setApprovedBy(admin);
        student.setApprovedAt(LocalDateTime.of(2026, 1, 1, 10, 0));
        student.setRejectionReason("RA inválido");
        entityManager.persist(student);
        entityManager.flush();
        entityManager.clear();

        User found = entityManager.find(User.class, student.getId());

        assertEquals("Estudante", found.getName());
        assertEquals("estudante@teste.com", found.getEmail());
        assertEquals("hash", found.getPasswordHash());
        assertEquals(UserRole.ESTUDANTE, found.getRole());
        assertEquals("5100000", found.getRa());
        assertEquals(UserStatus.REJEITADO, found.getStatus());
        assertEquals(admin.getId(), found.getApprovedBy().getId());
        assertEquals(LocalDateTime.of(2026, 1, 1, 10, 0), found.getApprovedAt());
        assertEquals("RA inválido", found.getRejectionReason());
        assertNotNull(found.getCreatedAt());
        assertNotNull(found.getUpdatedAt());
    }
}
