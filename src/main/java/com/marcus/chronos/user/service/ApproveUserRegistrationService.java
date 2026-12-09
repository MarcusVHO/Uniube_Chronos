package com.marcus.chronos.user.service;

import com.marcus.chronos.shared.connector.CurrentUserProvider;
import com.marcus.chronos.shared.exception.user.InvalidUserStatusException;
import com.marcus.chronos.shared.exception.user.UserNotFoundException;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.mapper.UserMapper;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ApproveUserRegistrationService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public UserResponse approve(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        if (user.getRole() != UserRole.ESTUDANTE || user.getStatus() != UserStatus.PENDENTE) {
            throw new InvalidUserStatusException("Somente estudantes pendentes podem ser aprovados");
        }
        user.setStatus(UserStatus.ATIVO);
        user.setApprovedAt(LocalDateTime.now());
        currentUserProvider.currentUserId()
                .ifPresent(approverId -> user.setApprovedBy(userRepository.getReferenceById(approverId)));
        return userMapper.toResponse(userRepository.saveAndFlush(user));
    }
}
