package com.marcus.chronos.user.mapper;

import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        User approvedBy = user.getApprovedBy();
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getRa(),
                user.getStatus(),
                approvedBy == null ? null : approvedBy.getId(),
                user.getApprovedAt(),
                user.getRejectionReason(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
