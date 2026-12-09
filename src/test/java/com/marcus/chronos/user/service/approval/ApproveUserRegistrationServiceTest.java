package com.marcus.chronos.user.service.approval;

import com.marcus.chronos.shared.exception.user.InvalidUserStatusException;
import com.marcus.chronos.shared.exception.user.UserNotFoundException;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.mapper.UserMapper;
import com.marcus.chronos.user.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ApproveUserRegistrationServiceTest {

    private final UserRepository repository = mock(UserRepository.class);

    @Test
    void recordsWhoApproved() {
        User student = user(UserRole.ESTUDANTE, UserStatus.PENDENTE);
        User admin = user(UserRole.ADMIN, UserStatus.ATIVO);
        when(repository.findById(2L)).thenReturn(Optional.of(student));
        when(repository.getReferenceById(1L)).thenReturn(admin);
        when(repository.saveAndFlush(student)).thenReturn(student);

        service(Optional.of(1L)).approve(2L);

        assertEquals(UserStatus.ATIVO, student.getStatus());
        assertEquals(admin, student.getApprovedBy());
        assertNotNull(student.getApprovedAt());
    }

    @Test
    void rejectsWhoIsNotAPendingStudent() {
        when(repository.findById(1L)).thenReturn(Optional.of(user(UserRole.ESTUDANTE, UserStatus.ATIVO)));
        when(repository.findById(2L)).thenReturn(Optional.of(user(UserRole.DOCENTE, UserStatus.PENDENTE)));

        assertThrows(InvalidUserStatusException.class, () -> service(Optional.empty()).approve(1L));
        assertThrows(InvalidUserStatusException.class, () -> service(Optional.empty()).approve(2L));
        assertThrows(UserNotFoundException.class, () -> service(Optional.empty()).approve(3L));
    }

    private ApproveUserRegistrationService service(Optional<Long> currentUserId) {
        return new ApproveUserRegistrationService(repository, new UserMapper(),
                new StudentApprover(repository, () -> currentUserId));
    }

    private User user(UserRole role, UserStatus status) {
        return new User("1", "Nome", "nome@teste.com", "hash", role, status);
    }
}
