package com.marcus.chronos.user.service.approval;

import com.marcus.chronos.shared.connector.CurrentUserProvider;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** Mudança aplicada tanto na aprovação individual quanto na em massa. */
@Component
@RequiredArgsConstructor
public class StudentApprover {

    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    public void approve(User student) {
        student.setStatus(UserStatus.ATIVO);
        student.setApprovedAt(LocalDateTime.now());
        currentUserProvider.currentUserId()
                .ifPresent(approverId -> student.setApprovedBy(userRepository.getReferenceById(approverId)));
    }
}
