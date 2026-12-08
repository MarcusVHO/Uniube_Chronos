
package com.marcus.chronos.user.service;

import com.marcus.chronos.user.dto.request.CreateUserRequest;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateUserServiceTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private CreateUserService service;

    private CreateUserRequest request;

    @BeforeEach
    void setUp() {
        request = new CreateUserRequest(
                "Marcus",
                "123456"
        );
    }

    @Test
    void deveCriarUsuarioEstudante() {

        service.createEstudante(request);

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(repository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals(UserRole.ESTUDANTE, savedUser.getRole());
        assertEquals("Marcus", savedUser.getName());
        assertEquals("123456", savedUser.getPasswordHash());
    }

    @Test
    void deveCriarUsuarioDocente() {

        service.createDocente(request);

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(repository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals(UserRole.DOCENTE, savedUser.getRole());
        assertEquals("Marcus", savedUser.getName());
        assertEquals("123456", savedUser.getPasswordHash());
    }

    @Test
    void deveCriarUsuarioAdmin() {

        service.createAdmin(request);

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(repository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals(UserRole.ADMIN, savedUser.getRole());
        assertEquals("Marcus", savedUser.getName());
        assertEquals("123456", savedUser.getPasswordHash());
    }

    @Test
    void deveSalvarUsuarioApenasUmaVez() {

        service.createEstudante(request);

        verify(repository, times(1)).save(any(User.class));
    }
}
