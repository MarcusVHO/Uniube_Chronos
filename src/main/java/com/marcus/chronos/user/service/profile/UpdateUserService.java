package com.marcus.chronos.user.service.profile;

import com.marcus.chronos.shared.exception.user.EmailAlreadyRegisteredException;
import com.marcus.chronos.shared.exception.user.UserNotFoundException;
import com.marcus.chronos.user.dto.request.UpdateUserRequest;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.mapper.UserMapper;
import com.marcus.chronos.user.repository.UserRepository;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateUserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        String email = request.email().toLowerCase(Locale.ROOT);
        if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException();
        }
        user.setName(request.name().strip());
        user.setEmail(email);
        return userMapper.toResponse(userRepository.saveAndFlush(user));
    }
}
