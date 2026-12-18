package com.symphony.symphony_lite_api.dto;

import java.time.Instant;

public record AuthResponse(String token, String tokenType, Instant expiresAt, UserResponse user) {
}
