package com.marcus.chronos.user.service.registration;

import com.marcus.chronos.shared.connector.PasswordHasher;
import com.marcus.chronos.shared.exception.user.EmailAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.user.RaAlreadyRegisteredException;
import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.mapper.UserMapper;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/** Passos comuns a todos os tipos de cadastro de usuário. */
@Component
@RequiredArgsConstructor
public class UserRegister {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final UserMapper userMapper;

    @Transactional
    public UserResponse register(RegisterUserRequest request, UserRole role, UserStatus status) {
        String ra = request.ra().strip();
        if (userRepository.existsByRa(ra)) {
            throw new RaAlreadyRegisteredException();
        }
        String email = request.email().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException();
        }
        User user = new User(ra, request.name().strip(), email, passwordHasher.hash(request.password()), role, status);
        return userMapper.toResponse(userRepository.save(user));
    }
}
