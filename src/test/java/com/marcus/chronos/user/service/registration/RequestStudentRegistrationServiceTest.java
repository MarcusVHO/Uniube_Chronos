package com.marcus.chronos.user.service.registration;

import com.marcus.chronos.shared.connector.PasswordHasher;
import com.marcus.chronos.shared.exception.user.EmailAlreadyRegisteredException;
import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.dto.response.RegistrationRequestResponse;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RequestStudentRegistrationServiceTest {

    private static final RegisterUserRequest REQUEST =
            new RegisterUserRequest("1234", "Ana", "ana@teste.com", "senha-secreta");

    private UserRegister userRegister;
    private UserRepository userRepository;
    private PasswordHasher passwordHasher;
    private RequestStudentRegistrationService service;

    @BeforeEach
    void setUp() {
        userRegister = mock(UserRegister.class);
        userRepository = mock(UserRepository.class);
        passwordHasher = mock(PasswordHasher.class);
        service = new RequestStudentRegistrationService(userRegister, userRepository, passwordHasher);
    }

    private User rejected() {
        User user = new User("1234", "Nome antigo", "antigo@teste.com", "hash-antigo", UserRole.ESTUDANTE,
                UserStatus.REJEITADO);
        user.setRejectionReason("Dados incorretos");
        when(userRepository.findByRa("1234")).thenReturn(Optional.of(user));
        return user;
    }

    @Test
    void registersPendingStudent() {
        when(userRegister.register(REQUEST, UserRole.ESTUDANTE, UserStatus.PENDENTE)).thenReturn(new UserResponse(
                1L, "Ana", "ana@teste.com", UserRole.ESTUDANTE, "1234", UserStatus.PENDENTE,
                null, null, null, null, null));

        RegistrationRequestResponse response = service.request(REQUEST);

        assertEquals(new RegistrationRequestResponse("Cadastro enviado e em análise", UserStatus.PENDENTE), response);
    }

    @Test
    void reopensRejectedRegistrationWhenEmailIsTheSame() {
        User user = rejected();
        user.setEmail("ana@teste.com");
        when(passwordHasher.hash("senha-secreta")).thenReturn("hash-novo");

        RegistrationRequestResponse response = service.request(REQUEST);

        assertEquals(UserStatus.PENDENTE, response.status());
        assertEquals(UserStatus.PENDENTE, user.getStatus());
        assertEquals("Ana", user.getName());
        assertEquals("hash-novo", user.getPasswordHash());
        assertNull(user.getRejectionReason());
        verify(userRegister, never()).register(any(), any(), any());
    }

    @Test
    void reopensRejectedRegistrationWithCorrectedEmailWhenPasswordIsTheSame() {
        User user = rejected();
        when(passwordHasher.matches("senha-secreta", "hash-antigo")).thenReturn(true);
        when(passwordHasher.hash("senha-secreta")).thenReturn("hash-novo");

        service.request(REQUEST);

        assertEquals("ana@teste.com", user.getEmail());
        assertEquals(UserStatus.PENDENTE, user.getStatus());
    }

    @Test
    void refusesCorrectedEmailThatBelongsToAnotherUser() {
        rejected();
        when(passwordHasher.matches("senha-secreta", "hash-antigo")).thenReturn(true);
        when(userRepository.existsByEmail("ana@teste.com")).thenReturn(true);

        assertThrows(EmailAlreadyRegisteredException.class, () -> service.request(REQUEST));
    }

    @Test
    void doesNotReopenWithoutProofOfOwnership() {
        User user = rejected();
        when(passwordHasher.matches("senha-secreta", "hash-antigo")).thenReturn(false);
        when(userRegister.register(REQUEST, UserRole.ESTUDANTE, UserStatus.PENDENTE)).thenReturn(new UserResponse(
                1L, "Ana", "ana@teste.com", UserRole.ESTUDANTE, "1234", UserStatus.PENDENTE,
                null, null, null, null, null));

        service.request(REQUEST);

        assertEquals(UserStatus.REJEITADO, user.getStatus());
        verify(userRegister).register(REQUEST, UserRole.ESTUDANTE, UserStatus.PENDENTE);
    }
}
