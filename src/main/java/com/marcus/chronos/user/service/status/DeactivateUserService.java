package com.marcus.chronos.user.service.status;

import com.marcus.chronos.auth.service.SessionService;
import com.marcus.chronos.shared.exception.user.InvalidUserStatusException;
import com.marcus.chronos.shared.exception.user.UserNotFoundException;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.mapper.UserMapper;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeactivateUserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserStatusPolicy userStatusPolicy;
    private final SessionService sessionService;

    @Transactional
    public UserResponse deactivate(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        userStatusPolicy.requireCanChangeStatus(user);
        if (user.getStatus() != UserStatus.ATIVO) {
            throw new InvalidUserStatusException("Somente usuários ativos podem ser inativados");
        }
        user.setStatus(UserStatus.INATIVO);
        sessionService.closeAll(user.getId());
        return userMapper.toResponse(userRepository.saveAndFlush(user));
    }
}
