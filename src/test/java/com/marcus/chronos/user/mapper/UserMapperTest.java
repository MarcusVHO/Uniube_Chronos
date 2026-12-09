package com.marcus.chronos.user.mapper;

import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserMapperTest {

    private final UserMapper mapper = new UserMapper();

    @Test
    void mapsAllFields() {
        LocalDateTime date = LocalDateTime.of(2026, 1, 1, 10, 0);
        User admin = new User("Admin", "admin@teste.com", "hash", UserRole.ADMIN, UserStatus.ATIVO);
        ReflectionTestUtils.setField(admin, "id", 1L);
        User student = new User("Estudante", "estudante@teste.com", "hash", UserRole.ESTUDANTE, UserStatus.REJEITADO);
        ReflectionTestUtils.setField(student, "id", 2L);
        ReflectionTestUtils.setField(student, "createdAt", date);
        ReflectionTestUtils.setField(student, "updatedAt", date);
        student.setRa("5100000");
        student.setApprovedBy(admin);
        student.setApprovedAt(date);
        student.setRejectionReason("RA inválido");

        UserResponse expected = new UserResponse(2L, "Estudante", "estudante@teste.com", UserRole.ESTUDANTE,
                "5100000", UserStatus.REJEITADO, 1L, date, "RA inválido", date, date);

        assertEquals(expected, mapper.toResponse(student));
    }

    @Test
    void mapsUserWithoutApprover() {
        User user = new User("Estudante", "estudante@teste.com", "hash", UserRole.ESTUDANTE, UserStatus.PENDENTE);

        assertNull(mapper.toResponse(user).approvedById());
    }
}
