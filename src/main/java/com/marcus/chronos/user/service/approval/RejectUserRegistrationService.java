package com.marcus.chronos.user.service.approval;

import com.marcus.chronos.shared.exception.user.InvalidUserStatusException;
import com.marcus.chronos.shared.exception.user.UserNotFoundException;
import com.marcus.chronos.user.dto.request.RejectUserRequest;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.mapper.UserMapper;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RejectUserRegistrationService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserResponse reject(Long id, RejectUserRequest request) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        if (user.getRole() != UserRole.ESTUDANTE || user.getStatus() != UserStatus.PENDENTE) {
            throw new InvalidUserStatusException("Somente estudantes pendentes podem ser rejeitados");
        }
        user.setStatus(UserStatus.REJEITADO);
        user.setRejectionReason(request.rejectionReason().strip());
        return userMapper.toResponse(userRepository.saveAndFlush(user));
    }
}
