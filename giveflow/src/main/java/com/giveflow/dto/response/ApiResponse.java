package com.giveflow.dto.response;

/**
 * Generic {"success": true, "data": ...} envelope.
 * The frontend checks `json.success` before reading `json.data` on every
 * GET endpoint (NGOs, leaderboard), so every list/read endpoint wraps its
 * payload in this shape rather than returning a bare array.
 */
public record ApiResponse<T>(boolean success, T data) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data);
    }
}
