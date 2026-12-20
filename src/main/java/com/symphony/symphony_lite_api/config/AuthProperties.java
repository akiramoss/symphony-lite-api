package com.symphony.symphony_lite_api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("symphony.auth")
public record AuthProperties(int maxFailedLogins, Duration failedLoginWindow) {
}
