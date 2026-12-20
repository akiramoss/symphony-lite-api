package com.symphony.symphony_lite_api.service;

import com.symphony.symphony_lite_api.config.AuthProperties;
import com.symphony.symphony_lite_api.exception.TooManyRequestsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Counts the failed logins of each email in memory. It is per instance and starts empty on each restart,
 * which is enough for the single instance of the beta.
 */
@Component
@RequiredArgsConstructor
public class FailedLoginTracker {

    private static final int CLEANUP_THRESHOLD = 10_000;

    private final Map<String, Deque<Instant>> failures = new ConcurrentHashMap<>();
    private final AuthProperties properties;
    private final Clock clock;

    /** Throws if the email has used up its failed logins in the current window. */
    public void checkAllowed(String email) {
        Instant now = clock.instant();
        Deque<Instant> attempts = failures.get(key(email));
        if (attempts == null) {
            return;
        }
        synchronized (attempts) {
            dropExpired(attempts, now);
            if (attempts.size() >= properties.maxFailedLogins()) {
                Duration retryAfter = Duration.between(now, attempts.peekFirst().plus(properties.failedLoginWindow()));
                throw new TooManyRequestsException("Too many failed logins for this email, try again later", retryAfter);
            }
        }
    }

    public void recordFailure(String email) {
        Instant now = clock.instant();
        if (failures.size() > CLEANUP_THRESHOLD) {
            failures.values().removeIf(attempts -> {
                synchronized (attempts) {
                    dropExpired(attempts, now);
                    return attempts.isEmpty();
                }
            });
        }
        Deque<Instant> attempts = failures.computeIfAbsent(key(email), ignored -> new ArrayDeque<>());
        synchronized (attempts) {
            attempts.addLast(now);
        }
    }

    public void recordSuccess(String email) {
        failures.remove(key(email));
    }

    private void dropExpired(Deque<Instant> attempts, Instant now) {
        Instant oldestKept = now.minus(properties.failedLoginWindow());
        while (!attempts.isEmpty() && !attempts.peekFirst().isAfter(oldestKept)) {
            attempts.removeFirst();
        }
    }

    private static String key(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
