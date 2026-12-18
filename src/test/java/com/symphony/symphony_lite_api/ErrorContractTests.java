package com.symphony.symphony_lite_api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ErrorContractTests extends ApiTest {

    private static final long MISSING_ID = Long.MAX_VALUE;

    @Test
    @DisplayName("REQ-API-001 un error devuelve success, message, timestamp UTC y errors")
    void errorBodyHasContractFormat() throws Exception {
        CLOCK.set(Instant.parse("2033-01-01T10:15:30Z"));

        postSpace("", "Rehearsal space")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(not(emptyOrNullString())))
                .andExpect(jsonPath("$.timestamp").value("2033-01-01T10:15:30Z"))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message").value(not(emptyOrNullString())));
    }

    @Test
    @DisplayName("REQ-API-001 un error sin campos inválidos devuelve errors vacío")
    void errorWithoutFieldsHasEmptyErrors() throws Exception {
        mvc.perform(post("/api/spaces/{spaceId}/join/{userId}", MISSING_ID, createUser()))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors", hasSize(0)));
    }

    @Test
    @DisplayName("REQ-API-001 un cuerpo JSON mal formado responde 400 con el formato de error")
    void malformedJsonHasContractFormat() throws Exception {
        mvc.perform(post("/api/spaces").contentType(MediaType.APPLICATION_JSON).content("{\"name\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors", hasSize(0)));
    }

    @Test
    @DisplayName("REQ-API-001 un método HTTP no permitido responde con el formato de error")
    void unsupportedMethodHasContractFormat() throws Exception {
        mvc.perform(get("/api/users"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors", hasSize(0)));
    }

    @Test
    @DisplayName("REQ-API-001 una ruta inexistente responde 404 con el formato de error")
    void unknownRouteHasContractFormat() throws Exception {
        mvc.perform(get("/api/unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors", hasSize(0)));
    }

    @Test
    @DisplayName("REQ-API-004 un campo con un tipo JSON incorrecto responde 400 con ese campo")
    void fieldWithWrongJsonTypeIsBadRequest() throws Exception {
        mvc.perform(post("/api/spaces").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":{},\"description\":\"Rehearsal space\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("name")));
    }

    @Test
    @DisplayName("REQ-API-002 unirse a un space que no existe responde 404")
    void joinMissingSpaceIsNotFound() throws Exception {
        mvc.perform(post("/api/spaces/{spaceId}/join/{userId}", MISSING_ID, createUser()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("REQ-API-002 unir a un usuario que no existe responde 404")
    void joinMissingUserIsNotFound() throws Exception {
        mvc.perform(post("/api/spaces/{spaceId}/join/{userId}", createSpace(), MISSING_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("REQ-API-003 crear un usuario con un email repetido responde 409")
    void repeatedEmailIsConflict() throws Exception {
        long n = nextNumber();
        postUser("first" + n, "shared" + n + "@example.com").andExpect(status().isOk());

        postUser("second" + n, "shared" + n + "@example.com").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("REQ-API-003 crear un usuario con un username repetido responde 409")
    void repeatedUsernameIsConflict() throws Exception {
        long n = nextNumber();
        postUser("shared" + n, "first" + n + "@example.com").andExpect(status().isOk());

        postUser("shared" + n, "second" + n + "@example.com").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("REQ-API-003 unirse dos veces al mismo space responde 409")
    void joiningTwiceIsConflict() throws Exception {
        long space = createSpace();
        long user = createUser();
        join(space, user);

        mvc.perform(post("/api/spaces/{spaceId}/join/{userId}", space, user))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("REQ-API-004 un space sin nombre ni descripción responde 400 con ambos campos")
    void spaceWithBlankFieldsIsBadRequest() throws Exception {
        postSpace(" ", "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("name")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("description")));
    }

    @Test
    @DisplayName("REQ-API-004 un usuario sin username ni email responde 400 con ambos campos")
    void userWithoutFieldsIsBadRequest() throws Exception {
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("username")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("email")));
    }

    @Test
    @DisplayName("REQ-API-004 un usuario con un email mal formado responde 400")
    void userWithMalformedEmailIsBadRequest() throws Exception {
        postUser("musician" + nextNumber(), "not-an-email")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("email")));
    }

    @Test
    @DisplayName("REQ-ANA-002 tendencia sin hours responde 400")
    void trendingWithoutHoursIsBadRequest() throws Exception {
        mvc.perform(get("/api/spaces/trending"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("hours")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "721", "-1", "abc"})
    @DisplayName("REQ-ANA-002 tendencia con hours fuera de 1..720 responde 400")
    void trendingWithHoursOutOfRangeIsBadRequest(String hours) throws Exception {
        mvc.perform(get("/api/spaces/trending").param("hours", hours))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("hours")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "720"})
    @DisplayName("REQ-ANA-002 tendencia acepta hours en los extremos 1 y 720")
    void trendingAcceptsHoursAtBounds(String hours) throws Exception {
        mvc.perform(get("/api/spaces/trending").param("hours", hours))
                .andExpect(status().isOk());
    }

    private ResultActions postUser(String username, String email) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"email\":\"" + email + "\"}";
        return mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions postSpace(String name, String description) throws Exception {
        String body = "{\"name\":\"" + name + "\",\"description\":\"" + description + "\"}";
        return mvc.perform(post("/api/spaces").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
