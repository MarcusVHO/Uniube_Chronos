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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class RequestStudentRegistrationService {

    private static final String MESSAGE = "Cadastro enviado e em análise";

    private final UserRegister userRegister;
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    @Transactional
    public RegistrationRequestResponse request(RegisterUserRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        User rejected = userRepository.findByRa(request.ra().strip())
                .filter(user -> user.getRole() == UserRole.ESTUDANTE && user.getStatus() == UserStatus.REJEITADO)
                .filter(user -> proves(user, email, request.password()))
                .orElse(null);
        if (rejected != null) {
            reopen(rejected, request, email);
            return new RegistrationRequestResponse(MESSAGE, UserStatus.PENDENTE);
        }
        UserResponse user = userRegister.register(request, UserRole.ESTUDANTE, UserStatus.PENDENTE);
        return new RegistrationRequestResponse(MESSAGE, user.status());
    }

    // Quem só sabe o RA não reabre o cadastro de outra pessoa: precisa do e-mail ou da senha originais
    private boolean proves(User user, String email, String password) {
        return user.getEmail().equals(email) || passwordHasher.matches(password, user.getPasswordHash());
    }

    private void reopen(User user, RegisterUserRequest request, String email) {
        if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException();
        }
        user.setName(request.name().strip());
        user.setEmail(email);
        user.setPasswordHash(passwordHasher.hash(request.password()));
        user.setStatus(UserStatus.PENDENTE);
        user.setRejectionReason(null);
        userRepository.saveAndFlush(user);
    }
}
