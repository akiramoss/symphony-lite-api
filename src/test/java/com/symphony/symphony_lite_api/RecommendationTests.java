package com.symphony.symphony_lite_api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RecommendationTests extends ApiTest {

    private static String guitar(String minLevel) {
        return "[{\"instrument\":\"GUITAR\",\"minLevel\":\"" + minLevel + "\"}]";
    }

    @Test
    @DisplayName("REQ-SPC-007 recomienda spaces con plaza para un instrumento y nivel del usuario, por géneros en común y novedad")
    void recommendsMatchingSpacesOrderedByGenresThenNewest() throws Exception {
        Instant start = Instant.parse("2039-01-01T00:00:00Z");
        CLOCK.set(start);
        Session musician = register();
        authPut("/api/users/me/profile", musician,
                "{\"instruments\":[{\"instrument\":\"GUITAR\",\"level\":\"INTERMEDIATE\"}],\"genres\":[\"ROCK\",\"BLUES\"]}")
                .andExpect(status().isOk());
        Session owner = register();

        long oneGenreOlder = createSpace(owner, spaceBody("One genre older", "BAND", "Madrid", "[\"ROCK\"]", guitar("BEGINNER")));
        CLOCK.set(start.plus(Duration.ofMinutes(1)));
        long twoGenres = createSpace(owner, spaceBody("Two genres", "BAND", "Madrid", "[\"ROCK\",\"BLUES\"]", guitar("INTERMEDIATE")));
        CLOCK.set(start.plus(Duration.ofMinutes(2)));
        long levelTooHigh = createSpace(owner, spaceBody("Too hard", "BAND", "Madrid", "[\"ROCK\",\"BLUES\"]", guitar("ADVANCED")));
        CLOCK.set(start.plus(Duration.ofMinutes(3)));
        long otherInstrument = createSpace(owner, spaceBody("Drums only", "BAND", "Madrid", "[\"ROCK\"]",
                "[{\"instrument\":\"DRUMS\",\"minLevel\":\"BEGINNER\"}]"));
        CLOCK.set(start.plus(Duration.ofMinutes(4)));
        long alreadyMember = createSpace(owner, spaceBody("Already in", "BAND", "Madrid", "[\"ROCK\"]", guitar("BEGINNER")));
        join(alreadyMember, musician);
        CLOCK.set(start.plus(Duration.ofMinutes(5)));
        long oneGenreNewer = createSpace(owner, spaceBody("One genre newer", "BAND", "Madrid", "[\"BLUES\"]", guitar("BEGINNER")));

        Set<Long> created = Set.of(oneGenreOlder, twoGenres, levelTooHigh, otherInstrument, alreadyMember, oneGenreNewer);
        String json = authGet("/api/spaces/recommended", musician)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Long> recommended = ids(json, "$[*].id").stream().filter(created::contains).toList();

        assertThat(recommended).containsExactly(twoGenres, oneGenreNewer, oneGenreOlder);
    }

    @Test
    @DisplayName("REQ-AUTH-004 los recomendados piden token")
    void recommendedNeedsToken() throws Exception {
        mvc.perform(get("/api/spaces/recommended")).andExpect(status().isUnauthorized());
    }
}
