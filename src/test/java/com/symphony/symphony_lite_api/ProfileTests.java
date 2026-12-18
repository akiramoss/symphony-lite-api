package com.symphony.symphony_lite_api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProfileTests extends ApiTest {

    private static final String FULL_PROFILE = """
            {"city":"Madrid","bio":"Funk bass player",
             "instruments":[{"instrument":"BASS","level":"ADVANCED"},{"instrument":"VOCALS","level":"BEGINNER"}],
             "genres":["FUNK","SOUL"]}""";

    @Test
    @DisplayName("REQ-PRF-001 editar el perfil propio lo guarda y lo devuelve")
    void updateProfileStoresIt() throws Exception {
        Session user = register();

        authPut("/api/users/me/profile", user, FULL_PROFILE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.id()))
                .andExpect(jsonPath("$.city").value("Madrid"));

        authGet("/api/users/me", user)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Madrid"))
                .andExpect(jsonPath("$.bio").value("Funk bass player"))
                .andExpect(jsonPath("$.instruments", hasSize(2)))
                .andExpect(jsonPath("$.instruments[*].instrument", containsInAnyOrder("BASS", "VOCALS")))
                .andExpect(jsonPath("$.instruments[?(@.instrument == 'BASS')].level", contains("ADVANCED")))
                .andExpect(jsonPath("$.genres", containsInAnyOrder("FUNK", "SOUL")));
    }

    @Test
    @DisplayName("REQ-PRF-001 editar el perfil sustituye el anterior entero")
    void updateProfileReplacesPrevious() throws Exception {
        Session user = register();
        authPut("/api/users/me/profile", user, FULL_PROFILE).andExpect(status().isOk());

        authPut("/api/users/me/profile", user,
                "{\"instruments\":[{\"instrument\":\"DRUMS\",\"level\":\"INTERMEDIATE\"}],\"genres\":[\"ROCK\"]}")
                .andExpect(status().isOk());

        authGet("/api/users/me", user)
                .andExpect(jsonPath("$.city").doesNotExist())
                .andExpect(jsonPath("$.instruments[*].instrument", contains("DRUMS")))
                .andExpect(jsonPath("$.genres", contains("ROCK")));
    }

    @Test
    @DisplayName("REQ-PRF-001 una bio de más de 500 caracteres o una ciudad de más de 100 responden 400")
    void tooLongBioOrCityIsBadRequest() throws Exception {
        Session user = register();

        authPut("/api/users/me/profile", user, "{\"bio\":\"" + "b".repeat(501) + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("bio")));
        authPut("/api/users/me/profile", user, "{\"city\":\"" + "c".repeat(101) + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("city")));
        authPut("/api/users/me/profile", user, "{\"bio\":\"" + "b".repeat(500) + "\",\"city\":\"" + "c".repeat(100) + "\"}")
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("REQ-PRF-001 un instrumento repetido responde 400 con el campo instruments")
    void repeatedInstrumentIsBadRequest() throws Exception {
        authPut("/api/users/me/profile", register(),
                "{\"instruments\":[{\"instrument\":\"BASS\",\"level\":\"BEGINNER\"},{\"instrument\":\"BASS\",\"level\":\"ADVANCED\"}]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("instruments")));
    }

    @Test
    @DisplayName("REQ-PRF-002 el perfil de otro músico se ve sin su email")
    void otherProfileHidesEmail() throws Exception {
        Session musician = register();
        authPut("/api/users/me/profile", musician, FULL_PROFILE).andExpect(status().isOk());

        authGet("/api/users/" + musician.id(), register())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(musician.username()))
                .andExpect(jsonPath("$.city").value("Madrid"))
                .andExpect(jsonPath("$.instruments", hasSize(2)))
                .andExpect(jsonPath("$.email").doesNotExist());
    }

    @Test
    @DisplayName("REQ-API-002 ver un usuario que no existe responde 404")
    void missingUserIsNotFound() throws Exception {
        authGet("/api/users/" + Long.MAX_VALUE, register()).andExpect(status().isNotFound());
    }
}
