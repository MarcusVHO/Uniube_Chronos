package com.marcus.chronos.user.dto.response;

import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String name,
        String email,
        UserRole role,
        String ra,
        UserStatus status,
        Long approvedById,
        LocalDateTime approvedAt,
        String rejectionReason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
