package com.symphony.symphony_lite_api;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "symphony.jwt.secret=test-signing-key-with-at-least-32-bytes",
        "symphony.jwt.ttl=1h"
})
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
abstract class ApiTest {

    static final MutableClock CLOCK = new MutableClock(Instant.parse("2030-01-01T00:00:00Z"));
    static final String PASSWORD = "correct-horse";
    private static final AtomicLong SEQUENCE = new AtomicLong();

    @Autowired
    MockMvc mvc;

    @TestBean
    private Clock clock;

    static Clock clock() {
        return CLOCK;
    }

    record Session(long id, String username, String email, String token) {
        String bearer() {
            return "Bearer " + token;
        }
    }

    Session register() throws Exception {
        long n = nextNumber();
        String json = register("musician" + n, "musician" + n + "@example.com", PASSWORD)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return new Session(((Number) JsonPath.read(json, "$.user.id")).longValue(),
                JsonPath.read(json, "$.user.username"), JsonPath.read(json, "$.user.email"),
                JsonPath.read(json, "$.token"));
    }

    ResultActions register(String username, String email, String password) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"email\":\"" + email
                + "\",\"password\":\"" + password + "\"}";
        return mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    long createSpace() throws Exception {
        long n = nextNumber();
        return idOf(postSpace(register(), "Band " + n, "Rehearsal space " + n)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    ResultActions postSpace(Session user, String name, String description) throws Exception {
        String body = "{\"name\":\"" + name + "\",\"description\":\"" + description + "\",\"type\":\"BAND\"}";
        return authPost("/api/spaces", user, body);
    }

    long createSpace(Session owner, String body) throws Exception {
        return idOf(authPost("/api/spaces", owner, body)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    /** Body of a space; {@code positions} is a JSON array such as [{"instrument":"DRUMS","minLevel":"BEGINNER"}]. */
    static String spaceBody(String name, String type, String city, String genres, String positions) {
        return "{\"name\":\"" + name + "\",\"description\":\"Rehearsals every week\",\"type\":\"" + type
                + "\",\"city\":\"" + city + "\",\"genres\":" + genres + ",\"openPositions\":" + positions + "}";
    }

    ResultActions authGet(String url, Session user) throws Exception {
        return mvc.perform(get(url).header(HttpHeaders.AUTHORIZATION, user.bearer()));
    }

    ResultActions authPost(String url, Session user, String body) throws Exception {
        return mvc.perform(post(url).header(HttpHeaders.AUTHORIZATION, user.bearer())
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    ResultActions authPut(String url, Session user, String body) throws Exception {
        return mvc.perform(put(url).header(HttpHeaders.AUTHORIZATION, user.bearer())
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    ResultActions authDelete(String url, Session user) throws Exception {
        return mvc.perform(delete(url).header(HttpHeaders.AUTHORIZATION, user.bearer()));
    }

    void join(long spaceId, Session user) throws Exception {
        joinRequest(spaceId, user).andExpect(status().isOk());
    }

    ResultActions joinRequest(long spaceId, Session user) throws Exception {
        return mvc.perform(post("/api/spaces/{spaceId}/join", spaceId)
                .header(HttpHeaders.AUTHORIZATION, user.bearer()));
    }

    List<Long> spaceIds(String url) throws Exception {
        String json = mvc.perform(get(url)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return ids(json, "$[*].id");
    }

    static List<Long> ids(String json, String path) {
        List<Number> ids = JsonPath.read(json, path);
        return ids.stream().map(Number::longValue).toList();
    }

    long nextNumber() {
        return SEQUENCE.incrementAndGet();
    }

    private static long idOf(String json) {
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }
}
