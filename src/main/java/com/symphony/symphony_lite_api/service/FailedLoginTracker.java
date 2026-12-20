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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Counts the login attempts of each email in memory, keyed by the exact email the login looks up. Each attempt
 * is reserved before the password is checked, so parallel requests cannot go past the limit; a successful login
 * clears the email. It is per instance and starts empty on each restart, which is enough for the single
 * instance of the beta.
 */
@Component
@RequiredArgsConstructor
public class FailedLoginTracker {

    private static final Duration CLEANUP_INTERVAL = Duration.ofMinutes(1);

    private final Map<String, Deque<Instant>> attempts = new ConcurrentHashMap<>();
    private final AtomicReference<Instant> lastCleanup = new AtomicReference<>(Instant.EPOCH);
    private final AuthProperties properties;
    private final Clock clock;

    /** Reserves one attempt for the email, or throws if it has used up its attempts in the current window. */
    public void reserveAttempt(String email) {
        Instant now = clock.instant();
        cleanUpNowAndThen(now);
        attempts.compute(email, (key, times) -> {
            Deque<Instant> kept = times == null ? new ArrayDeque<>(properties.maxFailedLogins()) : times;
            dropExpired(kept, now);
            if (kept.size() >= properties.maxFailedLogins()) {
                Duration retryAfter = Duration.between(now, kept.peekFirst().plus(properties.failedLoginWindow()));
                throw new TooManyRequestsException("Too many failed logins for this email, try again later", retryAfter);
            }
            kept.addLast(now);
            return kept;
        });
    }

    public void recordSuccess(String email) {
        attempts.remove(email);
    }

    private void cleanUpNowAndThen(Instant now) {
        Instant last = lastCleanup.get();
        if (now.isBefore(last.plus(CLEANUP_INTERVAL)) || !lastCleanup.compareAndSet(last, now)) {
            return;
        }
        for (String email : attempts.keySet()) {
            attempts.computeIfPresent(email, (key, times) -> {
                dropExpired(times, now);
                return times.isEmpty() ? null : times;
            });
        }
    }

    private void dropExpired(Deque<Instant> times, Instant now) {
        Instant oldestKept = now.minus(properties.failedLoginWindow());
        while (!times.isEmpty() && !times.peekFirst().isAfter(oldestKept)) {
            times.removeFirst();
        }
    }
}
