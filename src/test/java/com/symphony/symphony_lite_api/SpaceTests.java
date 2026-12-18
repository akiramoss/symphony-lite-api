package com.symphony.symphony_lite_api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SpaceTests extends ApiTest {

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
}
