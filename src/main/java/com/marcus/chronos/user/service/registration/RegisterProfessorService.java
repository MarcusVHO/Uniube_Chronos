package com.marcus.chronos.user.service.registration;

import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegisterProfessorService {

    private final UserRegister userRegister;

    public UserResponse register(RegisterUserRequest request) {
        return userRegister.register(request, UserRole.DOCENTE, UserStatus.ATIVO);
    }
}
