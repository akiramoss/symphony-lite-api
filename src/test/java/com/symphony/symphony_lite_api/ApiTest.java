package com.symphony.symphony_lite_api;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
abstract class ApiTest {

    static final MutableClock CLOCK = new MutableClock(Instant.parse("2030-01-01T00:00:00Z"));
    private static final AtomicLong SEQUENCE = new AtomicLong();

    @Autowired
    MockMvc mvc;

    @TestBean
    private Clock clock;

    static Clock clock() {
        return CLOCK;
    }

    long createUser() throws Exception {
        long n = SEQUENCE.incrementAndGet();
        String body = "{\"username\":\"musician" + n + "\",\"email\":\"musician" + n + "@example.com\"}";
        return idOf(mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    long createSpace() throws Exception {
        long n = SEQUENCE.incrementAndGet();
        String body = "{\"name\":\"Band " + n + "\",\"description\":\"Rehearsal space " + n + "\"}";
        return idOf(mvc.perform(post("/api/spaces").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    void join(long spaceId, long userId) throws Exception {
        mvc.perform(post("/api/spaces/{spaceId}/join/{userId}", spaceId, userId))
                .andExpect(status().isOk());
    }

    List<Long> spaceIds(String url) throws Exception {
        String json = mvc.perform(get(url)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Number> ids = JsonPath.read(json, "$[*].id");
        return ids.stream().map(Number::longValue).toList();
    }

    long nextNumber() {
        return SEQUENCE.incrementAndGet();
    }

    private static long idOf(String json) {
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }
}
