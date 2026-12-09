package com.marcus.chronos.user.service;

import com.marcus.chronos.shared.exception.user.UserNotFoundException;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.mapper.UserMapper;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindUserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public UserResponse find(UserRole role, Long id) {
        return userRepository.findById(id)
                .filter(user -> user.getRole() == role)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}
