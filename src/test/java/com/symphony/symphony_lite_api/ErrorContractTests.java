package com.symphony.symphony_lite_api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.time.Instant;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ErrorContractTests extends ApiTest {

    private static final long MISSING_ID = Long.MAX_VALUE;

    @Test
    @DisplayName("REQ-API-001 un error devuelve success, message, timestamp UTC y errors")
    void errorBodyHasContractFormat() throws Exception {
        CLOCK.set(Instant.parse("2033-01-01T10:15:30Z"));
        Session user = register();

        postSpace(user, "", "Rehearsal space")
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
        joinRequest(MISSING_ID, register())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors", hasSize(0)));
    }

    @Test
    @DisplayName("REQ-API-001 un cuerpo JSON mal formado responde 400 con el formato de error")
    void malformedJsonHasContractFormat() throws Exception {
        mvc.perform(post("/api/spaces").header(HttpHeaders.AUTHORIZATION, register().bearer())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors", hasSize(0)));
    }

    @Test
    @DisplayName("REQ-API-001 un método HTTP no permitido responde con el formato de error")
    void unsupportedMethodHasContractFormat() throws Exception {
        mvc.perform(put("/api/spaces/top").header(HttpHeaders.AUTHORIZATION, register().bearer()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors", hasSize(0)));
    }

    @Test
    @DisplayName("REQ-API-001 una ruta inexistente responde 404 con el formato de error")
    void unknownRouteHasContractFormat() throws Exception {
        mvc.perform(get("/api/unknown").header(HttpHeaders.AUTHORIZATION, register().bearer()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors", hasSize(0)));
    }

    @Test
    @DisplayName("REQ-API-004 un campo con un tipo JSON incorrecto responde 400 con ese campo")
    void fieldWithWrongJsonTypeIsBadRequest() throws Exception {
        mvc.perform(post("/api/spaces").header(HttpHeaders.AUTHORIZATION, register().bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":{},\"description\":\"Rehearsal space\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("name")));
    }

    @Test
    @DisplayName("REQ-API-002 unirse a un space que no existe responde 404")
    void joinMissingSpaceIsNotFound() throws Exception {
        joinRequest(MISSING_ID, register()).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("REQ-API-003 registrar un email repetido responde 409")
    void repeatedEmailIsConflict() throws Exception {
        long n = nextNumber();
        register("first" + n, "shared" + n + "@example.com", PASSWORD).andExpect(status().isCreated());

        register("second" + n, "shared" + n + "@example.com", PASSWORD).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("REQ-API-003 registrar un username repetido responde 409")
    void repeatedUsernameIsConflict() throws Exception {
        long n = nextNumber();
        register("shared" + n, "first" + n + "@example.com", PASSWORD).andExpect(status().isCreated());

        register("shared" + n, "second" + n + "@example.com", PASSWORD).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("REQ-API-003 unirse dos veces al mismo space responde 409")
    void joiningTwiceIsConflict() throws Exception {
        long space = createSpace();
        Session user = register();
        join(space, user);

        joinRequest(space, user).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("REQ-API-004 un space sin nombre ni descripción responde 400 con ambos campos")
    void spaceWithBlankFieldsIsBadRequest() throws Exception {
        postSpace(register(), " ", "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("name")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("description")));
    }

    @Test
    @DisplayName("REQ-API-004 un registro sin campos responde 400 con username, email y password")
    void registerWithoutFieldsIsBadRequest() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("username")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("email")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("password")));
    }

    @Test
    @DisplayName("REQ-API-004 un registro con un email mal formado responde 400")
    void registerWithMalformedEmailIsBadRequest() throws Exception {
        register("musician" + nextNumber(), "not-an-email", PASSWORD)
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
}
