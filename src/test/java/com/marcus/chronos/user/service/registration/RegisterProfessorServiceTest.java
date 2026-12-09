package com.marcus.chronos.user.service.registration;

import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class RegisterProfessorServiceTest {

    @Test
    void registersActiveProfessor() {
        UserRegister registrar = mock(UserRegister.class);
        RegisterUserRequest request = new RegisterUserRequest("1234", "Ana", "ana@teste.com", "senha-secreta");

        new RegisterProfessorService(registrar).register(request);

        verify(registrar).register(request, UserRole.DOCENTE, UserStatus.ATIVO);
    }
}
