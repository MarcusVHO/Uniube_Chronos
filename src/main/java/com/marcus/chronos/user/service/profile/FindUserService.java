package com.marcus.chronos.user.service.profile;

import com.marcus.chronos.shared.exception.user.UserNotFoundException;
import com.marcus.chronos.user.dto.response.UserResponse;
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
    public UserResponse find(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}
