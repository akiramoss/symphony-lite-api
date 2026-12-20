package com.symphony.symphony_lite_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 2, max = 40) String username,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8) @MaxUtf8Bytes(72) String password,
        // Honeypot: the web hides this field from people, so only bots fill it in.
        @Size(max = 0) String website) {
}
