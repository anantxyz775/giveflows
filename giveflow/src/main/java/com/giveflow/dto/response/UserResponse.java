package com.giveflow.dto.response;

import com.giveflow.entity.Role;
import com.giveflow.entity.User;
import lombok.Builder;

import java.util.UUID;

/**
 * Public-facing view of a User. Deliberately excludes the password hash.
 */
@Builder
public record UserResponse(
        UUID id,
        String fullName,
        String email,
        Role role
) {
    public static UserResponse fromEntity(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}
