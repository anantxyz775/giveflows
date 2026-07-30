package com.giveflow.dto.response;

import lombok.Builder;

/**
 * Returned after successful login/register. Client stores the token
 * and sends it as "Authorization: Bearer {token}" on subsequent requests.
 */
@Builder
public record AuthResponse(
        String token,
        String tokenType,
        UserResponse user
) {
    public static AuthResponse of(String token, UserResponse user) {
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .user(user)
                .build();
    }
}
