package com.symphony.symphony_lite_api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyticsTests extends ApiTest {

    @Test
    @DisplayName("REQ-ANA-001 top ordena los spaces unidos de más a menos uniones")
    void topOrdersJoinedSpacesByJoins() throws Exception {
        CLOCK.set(Instant.parse("2030-01-01T00:00:00Z"));
        long lessPopular = createSpace();
        long popular = createSpace();
        long notJoined = createSpace();
        join(lessPopular, createUser());
        join(popular, createUser());
        join(popular, createUser());

        List<Long> top = spaceIds("/api/spaces/top");

        assertThat(top).containsSubsequence(popular, lessPopular).doesNotContain(notJoined);
    }

    @Test
    @DisplayName("REQ-ANA-002 tendencia ordena los spaces por uniones dentro de la ventana")
    void trendingOrdersSpacesByJoinsInWindow() throws Exception {
        CLOCK.set(Instant.parse("2031-01-01T00:00:00Z"));
        long lessPopular = createSpace();
        long popular = createSpace();
        join(lessPopular, createUser());
        join(popular, createUser());
        join(popular, createUser());

        List<Long> trending = spaceIds("/api/spaces/trending?hours=1");

        assertThat(trending).containsSubsequence(popular, lessPopular);
    }

    @Test
    @DisplayName("REQ-ANA-002 tendencia no cuenta uniones anteriores a la ventana")
    void trendingIgnoresJoinsBeforeWindow() throws Exception {
        Instant start = Instant.parse("2032-01-01T00:00:00Z");
        CLOCK.set(start);
        long old = createSpace();
        long recent = createSpace();
        join(old, createUser());
        join(old, createUser());
        CLOCK.set(start.plus(Duration.ofHours(3)));
        join(recent, createUser());

        List<Long> trending = spaceIds("/api/spaces/trending?hours=2");

        assertThat(trending).contains(recent).doesNotContain(old);
    }
}
