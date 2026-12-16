package com.symphony.symphony_lite_api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AnalyticsTests {

    private static final MutableClock CLOCK = new MutableClock(Instant.parse("2030-01-01T00:00:00Z"));
    private static final AtomicLong SEQUENCE = new AtomicLong();

    @Autowired
    private MockMvc mvc;

    @TestBean
    private Clock clock;

    static Clock clock() {
        return CLOCK;
    }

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

    private long createUser() throws Exception {
        long n = SEQUENCE.incrementAndGet();
        String body = "{\"username\":\"musician" + n + "\",\"email\":\"musician" + n + "@example.com\"}";
        return idOf(mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    private long createSpace() throws Exception {
        long n = SEQUENCE.incrementAndGet();
        String body = "{\"name\":\"Band " + n + "\",\"description\":\"Rehearsal space " + n + "\"}";
        return idOf(mvc.perform(post("/api/spaces").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    private void join(long spaceId, long userId) throws Exception {
        mvc.perform(post("/api/spaces/{spaceId}/join/{userId}", spaceId, userId))
                .andExpect(status().isOk());
    }

    private List<Long> spaceIds(String url) throws Exception {
        String json = mvc.perform(get(url)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Number> ids = JsonPath.read(json, "$[*].id");
        return ids.stream().map(Number::longValue).toList();
    }

    private static long idOf(String json) {
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }
}
