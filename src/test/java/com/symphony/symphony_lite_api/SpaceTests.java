package com.symphony.symphony_lite_api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SpaceTests extends ApiTest {

    private static final String DRUMS_POSITION = "[{\"instrument\":\"DRUMS\",\"minLevel\":\"INTERMEDIATE\"}]";

    @Test
    @DisplayName("REQ-SPC-001 unirse con el token une al usuario del token y devuelve el space")
    void joinWithTokenJoinsTokenUser() throws Exception {
        CLOCK.set(Instant.parse("2035-01-01T00:00:00Z"));
        long space = createSpace();
        Session first = register();
        Session second = register();

        joinRequest(space, first)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(space));
        joinRequest(space, first).andExpect(status().isConflict());
        joinRequest(space, second).andExpect(status().isOk());

        assertThat(spaceIds("/api/spaces/trending?hours=1")).contains(space);
    }

    @Test
    @DisplayName("REQ-SPC-002 crear un space lo guarda con el usuario del token como dueño y miembro")
    void createSpaceWithOwnerAsMember() throws Exception {
        CLOCK.set(Instant.parse("2036-01-01T09:30:00Z"));
        Session owner = register();

        authPost("/api/spaces", owner, spaceBody("Funk Lavapies", "BAND", "Madrid", "[\"FUNK\",\"SOUL\"]", DRUMS_POSITION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Funk Lavapies"))
                .andExpect(jsonPath("$.type").value("BAND"))
                .andExpect(jsonPath("$.city").value("Madrid"))
                .andExpect(jsonPath("$.genres", containsInAnyOrder("FUNK", "SOUL")))
                .andExpect(jsonPath("$.owner.id").value(owner.id()))
                .andExpect(jsonPath("$.members[*].id", contains((int) owner.id())))
                .andExpect(jsonPath("$.openPositions", hasSize(1)))
                .andExpect(jsonPath("$.openPositions[0].id").isNumber())
                .andExpect(jsonPath("$.openPositions[0].instrument").value("DRUMS"))
                .andExpect(jsonPath("$.openPositions[0].minLevel").value("INTERMEDIATE"))
                .andExpect(jsonPath("$.createdAt").value("2036-01-01T09:30:00Z"));
    }

    @Test
    @DisplayName("REQ-SPC-002 un space sin tipo o con un nombre de más de 100 caracteres responde 400")
    void invalidSpaceIsBadRequest() throws Exception {
        Session owner = register();

        authPost("/api/spaces", owner, "{\"name\":\"Band\",\"description\":\"Rehearsals\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("type")));
        authPost("/api/spaces", owner, spaceBody("n".repeat(101), "BAND", "Madrid", "[]", "[]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("name")));
        authPost("/api/spaces", owner, spaceBody("Band", "BAND", "c".repeat(101), "[]", "[]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("city")));
        authPost("/api/spaces", owner, "{\"name\":\"Band\",\"description\":\"" + "d".repeat(1001) + "\",\"type\":\"BAND\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("description")));
    }

    @Test
    @DisplayName("REQ-SPC-002 un space en los límites de nombre, descripción y ciudad se acepta")
    void spaceAtLimitsIsAccepted() throws Exception {
        authPost("/api/spaces", register(), "{\"name\":\"" + "n".repeat(100) + "\",\"description\":\"" + "d".repeat(1000)
                        + "\",\"type\":\"PROJECT\",\"city\":\"" + "c".repeat(100) + "\"}")
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("REQ-SPC-002 la ciudad se guarda sin espacios al principio ni al final")
    void cityIsStoredTrimmed() throws Exception {
        String city = "TrimCity" + nextNumber();
        long space = createSpace(register(), spaceBody("Trimmed", "BAND", "  " + city + " ", "[]", "[]"));

        mvc.perform(get("/api/spaces/{spaceId}", space)).andExpect(jsonPath("$.city").value(city));
        assertThat(searchIds("city=" + city)).containsExactly(space);
    }

    @Test
    @DisplayName("REQ-API-003 el dueño que intenta unirse a su space recibe 409")
    void ownerJoiningIsConflict() throws Exception {
        Session owner = register();
        long space = createSpace(owner, spaceBody("Own band", "BAND", "Madrid", "[]", "[]"));

        joinRequest(space, owner).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("REQ-SPC-003 la búsqueda filtra por tipo, género, instrumento y ciudad, de más nuevo a más antiguo")
    void searchFiltersAndOrdersByNewest() throws Exception {
        String city = "SearchCity" + nextNumber();
        Instant start = Instant.parse("2037-01-01T00:00:00Z");
        CLOCK.set(start);
        Session owner = register();
        long rockBand = createSpace(owner, spaceBody("Rock band", "BAND", city, "[\"ROCK\"]",
                "[{\"instrument\":\"DRUMS\",\"minLevel\":\"BEGINNER\"},{\"instrument\":\"DRUMS\",\"minLevel\":\"ADVANCED\"}]"));
        CLOCK.set(start.plus(Duration.ofMinutes(1)));
        long jazzJam = createSpace(owner, spaceBody("Jazz jam", "JAM_SESSION", city.toLowerCase(), "[\"JAZZ\"]", "[]"));
        CLOCK.set(start.plus(Duration.ofMinutes(2)));
        createSpace(owner, spaceBody("Elsewhere", "BAND", "Other" + city, "[\"ROCK\"]", DRUMS_POSITION));

        assertThat(searchIds("city=" + city)).containsExactly(jazzJam, rockBand);
        assertThat(searchIds("city=" + city.toUpperCase() + "&type=BAND")).containsExactly(rockBand);
        assertThat(searchIds("city=" + city + "&genre=JAZZ")).containsExactly(jazzJam);
        assertThat(searchIds("city=" + city + "&instrument=DRUMS")).containsExactly(rockBand);
        mvc.perform(get("/api/spaces").param("city", city).param("instrument", "DRUMS"))
                .andExpect(jsonPath("$.totalItems").value(1));
        assertThat(searchIds("type=JAM_SESSION")).contains(jazzJam).doesNotContain(rockBand);
    }

    @Test
    @DisplayName("REQ-SPC-003 la búsqueda pagina con page desde 0 y size")
    void searchPaginates() throws Exception {
        String city = "PagedCity" + nextNumber();
        Instant start = Instant.parse("2038-01-01T00:00:00Z");
        CLOCK.set(start);
        Session owner = register();
        long older = createSpace(owner, spaceBody("Older", "BAND", city, "[]", "[]"));
        CLOCK.set(start.plus(Duration.ofMinutes(1)));
        createSpace(owner, spaceBody("Newer", "BAND", city, "[]", "[]"));

        mvc.perform(get("/api/spaces").param("city", city).param("page", "1").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id", contains((int) older)))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "51"})
    @DisplayName("REQ-SPC-003 un size fuera de 1..50 responde 400")
    void searchSizeOutOfRangeIsBadRequest(String size) throws Exception {
        mvc.perform(get("/api/spaces").param("size", size))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("size")));
    }

    @Test
    @DisplayName("REQ-SPC-004 el detalle devuelve dueño, miembros y plazas abiertas")
    void detailShowsOwnerMembersAndPositions() throws Exception {
        Session owner = register();
        Session member = register();
        long space = createSpace(owner, spaceBody("Detail band", "PROJECT", "Bilbao", "[\"INDIE\"]", DRUMS_POSITION));
        join(space, member);

        mvc.perform(get("/api/spaces/{spaceId}", space))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.owner.username").value(owner.username()))
                .andExpect(jsonPath("$.members[*].id", containsInAnyOrder((int) owner.id(), (int) member.id())))
                .andExpect(jsonPath("$.openPositions[*].instrument", contains("DRUMS")));
    }

    @Test
    @DisplayName("REQ-SPC-005 el dueño añade y cierra plazas abiertas")
    void ownerManagesPositions() throws Exception {
        Session owner = register();
        long space = createSpace(owner, spaceBody("Positions band", "BAND", "Sevilla", "[]", "[]"));

        String json = authPost("/api/spaces/" + space + "/positions", owner,
                        "{\"instrument\":\"SAXOPHONE\",\"minLevel\":\"ADVANCED\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openPositions[*].instrument", contains("SAXOPHONE")))
                .andReturn().getResponse().getContentAsString();
        long position = ids(json, "$.openPositions[*].id").get(0);

        authDelete("/api/spaces/" + space + "/positions/" + position, owner)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openPositions", hasSize(0)));
    }

    @Test
    @DisplayName("REQ-API-005 otro usuario no puede añadir ni cerrar plazas: 403 sin cambios")
    void otherUserCannotManagePositions() throws Exception {
        Session owner = register();
        Session intruder = register();
        long space = createSpace(owner, spaceBody("Guarded band", "BAND", "Sevilla", "[]", DRUMS_POSITION));
        long position = ids(mvc.perform(get("/api/spaces/{spaceId}", space)).andReturn().getResponse()
                .getContentAsString(), "$.openPositions[*].id").get(0);

        authPost("/api/spaces/" + space + "/positions", intruder, "{\"instrument\":\"BASS\",\"minLevel\":\"BEGINNER\"}")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
        authDelete("/api/spaces/" + space + "/positions/" + position, intruder)
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/spaces/{spaceId}", space))
                .andExpect(jsonPath("$.openPositions[*].id", contains((int) position)));
    }

    @Test
    @DisplayName("REQ-API-002 cerrar una plaza que no existe responde 404")
    void closingMissingPositionIsNotFound() throws Exception {
        Session owner = register();
        long space = createSpace(owner, spaceBody("No positions", "BAND", "Sevilla", "[]", "[]"));

        authDelete("/api/spaces/" + space + "/positions/" + Long.MAX_VALUE, owner)
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("REQ-SPC-006 un miembro sale del space")
    void memberLeaves() throws Exception {
        Session owner = register();
        Session member = register();
        long space = createSpace(owner, spaceBody("Leaving band", "BAND", "Valencia", "[]", "[]"));
        join(space, member);

        authPost("/api/spaces/" + space + "/leave", member, "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members[*].id", not(hasItem((int) member.id()))));
    }

    @Test
    @DisplayName("REQ-SPC-006 el dueño no puede salir y quien no es miembro recibe 409")
    void ownerOrStrangerCannotLeave() throws Exception {
        Session owner = register();
        long space = createSpace(owner, spaceBody("Stay band", "BAND", "Valencia", "[]", "[]"));

        authPost("/api/spaces/" + space + "/leave", owner, "").andExpect(status().isConflict());
        authPost("/api/spaces/" + space + "/leave", register(), "").andExpect(status().isConflict());

        mvc.perform(get("/api/spaces/{spaceId}", space))
                .andExpect(jsonPath("$.members[*].id", contains((int) owner.id())));
    }

    private List<Long> searchIds(String query) throws Exception {
        String json = mvc.perform(get("/api/spaces?" + query + "&size=50"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return ids(json, "$.items[*].id");
    }
}
