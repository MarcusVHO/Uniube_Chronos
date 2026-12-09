package com.marcus.chronos.user.service.registration;

import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.dto.response.RegistrationRequestResponse;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RequestStudentRegistrationServiceTest {

    @Test
    void registersPendingStudent() {
        UserRegister userRegister = mock(UserRegister.class);
        RegisterUserRequest request = new RegisterUserRequest("1234", "Ana", "ana@teste.com", "senha-secreta");
        when(userRegister.register(request, UserRole.ESTUDANTE, UserStatus.PENDENTE)).thenReturn(new UserResponse(
                1L, "Ana", "ana@teste.com", UserRole.ESTUDANTE, "1234", UserStatus.PENDENTE,
                null, null, null, null, null));

        RegistrationRequestResponse response = new RequestStudentRegistrationService(userRegister).request(request);

        assertEquals(new RegistrationRequestResponse("Cadastro enviado e em análise", UserStatus.PENDENTE), response);
    }
}
