package com.marcus.chronos.user.service;

import com.marcus.chronos.shared.exception.user.UserNotFoundException;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.mapper.UserMapper;
import com.marcus.chronos.user.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FindUserServiceTest {

    private final UserRepository repository = mock(UserRepository.class);
    private final FindUserService service = new FindUserService(repository, new UserMapper());

    @Test
    void rejectsUserWithAnotherRole() {
        User admin = new User("1", "Admin", "admin@teste.com", "hash", UserRole.ADMIN, UserStatus.ATIVO);
        when(repository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(UserNotFoundException.class, () -> service.find(UserRole.DOCENTE, 1L));
    }
}
