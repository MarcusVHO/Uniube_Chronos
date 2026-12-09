package com.marcus.chronos.user.service.registration;

import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.dto.response.RegistrationRequestResponse;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RequestStudentRegistrationService {

    private final UserRegister userRegister;

    public RegistrationRequestResponse request(RegisterUserRequest request) {
        UserResponse user = userRegister.register(request, UserRole.ESTUDANTE, UserStatus.PENDENTE);
        return new RegistrationRequestResponse("Cadastro enviado e em análise", user.status());
    }
}
