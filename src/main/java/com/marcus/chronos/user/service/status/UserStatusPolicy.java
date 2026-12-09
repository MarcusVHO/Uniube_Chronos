package com.marcus.chronos.user.service.status;

import com.marcus.chronos.shared.connector.CurrentUserProvider;
import com.marcus.chronos.shared.exception.auth.ForbiddenActionException;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Quem pode inativar ou reativar quem (RN-ACS-003, RN-ACS-004 e RN-ACS-006). */
@Component
@RequiredArgsConstructor
public class UserStatusPolicy {

    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    public void requireCanChangeStatus(User target) {
        User actor = currentUserProvider.currentUserId()
                .flatMap(userRepository::findById)
                .orElseThrow(UserStatusPolicy::denied);
        boolean allowed = switch (actor.getRole()) {
            case ADMIN -> !actor.getId().equals(target.getId());
            case GESTOR -> target.getRole() == UserRole.DOCENTE || target.getRole() == UserRole.ESTUDANTE;
            case DOCENTE, ESTUDANTE -> false;
        };
        if (!allowed) {
            throw denied();
        }
    }

    private static ForbiddenActionException denied() {
        return new ForbiddenActionException("Você não pode alterar a situação deste usuário");
    }
}
