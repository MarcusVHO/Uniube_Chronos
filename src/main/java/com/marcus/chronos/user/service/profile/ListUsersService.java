package com.marcus.chronos.user.service.profile;

import com.marcus.chronos.shared.response.PageResponse;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.mapper.UserMapper;
import com.marcus.chronos.user.repository.UserRepository;
import com.marcus.chronos.user.repository.UserSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ListUsersService {

    private static final int MAX_PAGE_SIZE = 100;

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(UserRole role, String name, String ra, UserStatus status,
                                           int page, int size) {
        PageRequest pageRequest = PageRequest.of(
                Math.max(page, 0),
                Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by("name", "id"));
        return PageResponse.from(userRepository
                .findAll(UserSpecifications.matching(role, name, ra, status), pageRequest)
                .map(userMapper::toResponse));
    }
}
