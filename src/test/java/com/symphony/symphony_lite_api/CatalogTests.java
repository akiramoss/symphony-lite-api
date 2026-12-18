package com.symphony.symphony_lite_api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CatalogTests extends ApiTest {

    @Test
    @DisplayName("REQ-API-006 el catálogo devuelve sin token instrumentos, niveles ordenados, géneros y tipos")
    void catalogListsAllowedValues() throws Exception {
        mvc.perform(get("/api/catalog"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.instruments", hasItems("GUITAR", "BASS", "DRUMS", "VOCALS")))
                .andExpect(jsonPath("$.levels", contains("BEGINNER", "INTERMEDIATE", "ADVANCED", "PROFESSIONAL")))
                .andExpect(jsonPath("$.genres", hasItems("ROCK", "JAZZ", "FUNK", "FLAMENCO")))
                .andExpect(jsonPath("$.spaceTypes", contains("BAND", "JAM_SESSION", "PROJECT")));
    }
}
