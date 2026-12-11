package com.marcus.chronos.academic.service;

import com.marcus.chronos.shared.exception.user.InvalidUserStatusException;
import com.marcus.chronos.shared.exception.user.UserNotFoundException;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Garante que o usuário de um vínculo é um professor ativo. */
@Component
@RequiredArgsConstructor
public class ProfessorFinder {

    private final UserRepository userRepository;

    public User findActive(Long professorId) {
        User user = userRepository.findById(professorId).orElseThrow(() -> new UserNotFoundException(professorId));
        if (user.getRole() != UserRole.DOCENTE || user.getStatus() != UserStatus.ATIVO) {
            throw new InvalidUserStatusException("Somente professores ativos podem ser vinculados");
        }
        return user;
    }
}
