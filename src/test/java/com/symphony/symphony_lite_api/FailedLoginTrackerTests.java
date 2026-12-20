package com.symphony.symphony_lite_api;

import com.symphony.symphony_lite_api.config.AuthProperties;
import com.symphony.symphony_lite_api.exception.TooManyRequestsException;
import com.symphony.symphony_lite_api.service.FailedLoginTracker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class FailedLoginTrackerTests {

    @Test
    @DisplayName("REQ-AUTH-005 con 50 intentos en paralelo sobre el mismo email solo pasan 5")
    void parallelAttemptsDoNotGoPastTheLimit() throws Exception {
        FailedLoginTracker tracker = new FailedLoginTracker(new AuthProperties(5, Duration.ofMinutes(15)),
                Clock.fixed(Instant.parse("2030-01-01T00:00:00Z"), ZoneOffset.UTC));
        ExecutorService pool = Executors.newFixedThreadPool(16);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        try {
            for (int i = 0; i < 50; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    try {
                        tracker.reserveAttempt("ana@example.com");
                        return true;
                    } catch (TooManyRequestsException e) {
                        return false;
                    }
                }));
            }
            start.countDown();
            long allowed = 0;
            for (Future<Boolean> result : results) {
                if (result.get(10, TimeUnit.SECONDS)) {
                    allowed++;
                }
            }
            assertThat(allowed).isEqualTo(5);
        } finally {
            pool.shutdownNow();
        }
    }
}
