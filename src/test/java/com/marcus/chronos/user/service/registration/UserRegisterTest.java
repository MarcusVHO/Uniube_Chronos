package com.marcus.chronos.user.service.registration;

import com.marcus.chronos.shared.connector.PasswordHasher;
import com.marcus.chronos.shared.exception.user.EmailAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.user.RaAlreadyRegisteredException;
import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.mapper.UserMapper;
import com.marcus.chronos.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserRegisterTest {

    private final UserRepository repository = mock(UserRepository.class);
    private final PasswordHasher hasher = mock(PasswordHasher.class);
    private final UserRegister registrar = new UserRegister(repository, hasher, new UserMapper());
    private final RegisterUserRequest request = new RegisterUserRequest(" 1234 ", " Ana ", "Ana@Teste.com", "senha-secreta");

    @Test
    void savesNormalizedUserWithHashedPassword() {
        when(hasher.hash("senha-secreta")).thenReturn("hash:senha-secreta");
        when(repository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        registrar.register(request, UserRole.DOCENTE, UserStatus.ATIVO);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(repository).save(saved.capture());
        assertEquals("1234", saved.getValue().getRa());
        assertEquals("Ana", saved.getValue().getName());
        assertEquals("ana@teste.com", saved.getValue().getEmail());
        assertEquals("hash:senha-secreta", saved.getValue().getPasswordHash());
        assertEquals(UserRole.DOCENTE, saved.getValue().getRole());
        assertEquals(UserStatus.ATIVO, saved.getValue().getStatus());
    }

    @Test
    void rejectsDuplicatedRa() {
        when(repository.existsByRa("1234")).thenReturn(true);

        assertThrows(RaAlreadyRegisteredException.class,
                () -> registrar.register(request, UserRole.DOCENTE, UserStatus.ATIVO));
        verify(repository, never()).save(any());
    }

    @Test
    void rejectsDuplicatedEmail() {
        when(repository.existsByEmail("ana@teste.com")).thenReturn(true);

        assertThrows(EmailAlreadyRegisteredException.class,
                () -> registrar.register(request, UserRole.DOCENTE, UserStatus.ATIVO));
        verify(repository, never()).save(any());
    }
}
