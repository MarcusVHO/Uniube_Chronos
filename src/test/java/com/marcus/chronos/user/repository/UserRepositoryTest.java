package com.marcus.chronos.user.repository;

import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository repository;

    private User student;

    @BeforeEach
    void setUp() {
        student = new User("Estudante", "repo@teste.com", "hash", UserRole.ESTUDANTE, UserStatus.PENDENTE);
        student.setRa("5199999");
        repository.saveAndFlush(student);
    }

    @Test
    void findsByEmail() {
        assertEquals(student, repository.findByEmail("repo@teste.com").orElseThrow());
        assertTrue(repository.findByEmail("outro@teste.com").isEmpty());
    }

    @Test
    void findsByRa() {
        assertEquals(student, repository.findByRa("5199999").orElseThrow());
        assertTrue(repository.findByRa("0000000").isEmpty());
    }

    @Test
    void findsByStatus() {
        assertTrue(repository.findByStatus(UserStatus.PENDENTE).contains(student));
        assertFalse(repository.findByStatus(UserStatus.ATIVO).contains(student));
    }

    @Test
    void checksExistenceByEmail() {
        assertTrue(repository.existsByEmail("repo@teste.com"));
        assertFalse(repository.existsByEmail("outro@teste.com"));
    }

    @Test
    void checksExistenceByRa() {
        assertTrue(repository.existsByRa("5199999"));
        assertFalse(repository.existsByRa("0000000"));
    }
}
