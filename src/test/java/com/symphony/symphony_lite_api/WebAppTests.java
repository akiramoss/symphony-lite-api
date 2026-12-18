package com.symphony.symphony_lite_api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The test classpath carries a fixture web in static/, standing in for the built React app. */
class WebAppTests extends ApiTest {

    @Test
    @DisplayName("REQ-API-007 un fichero de la web que existe se sirve tal cual y sin token")
    void existingWebFileIsServed() throws Exception {
        mvc.perform(get("/assets/app.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("symphony-test-asset")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/spaces/42", "/perfil", "/musicos/7"})
    @DisplayName("REQ-API-007 una ruta de la web devuelve su index.html sin pedir token")
    void webRouteFallsBackToIndex(String path) throws Exception {
        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("symphony-test-web")));
    }

    @Test
    @DisplayName("REQ-AUTH-004 una ruta de la web responde igual con un token inválido")
    void webRouteIgnoresInvalidToken() throws Exception {
        mvc.perform(get("/spaces/42").header("Authorization", "Bearer not-a-valid-token"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("symphony-test-web")));
    }

    @Test
    @DisplayName("REQ-API-007 la raíz de la web pasa a su index.html sin pedir token")
    void rootForwardsToIndex() throws Exception {
        // The servlet container follows this forward; MockMvc only records it (scripts/smoke.sh checks the real page).
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));
    }

    @Test
    @DisplayName("REQ-API-007 una ruta de la API que no existe responde 404 y no la web")
    void unknownApiRouteIsNotTheWeb() throws Exception {
        mvc.perform(get("/api/unknown").header("Authorization", register().bearer()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(content().string(not(containsString("symphony-test-web"))));
    }
}
