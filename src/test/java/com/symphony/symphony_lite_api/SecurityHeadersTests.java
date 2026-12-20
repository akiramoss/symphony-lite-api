package com.symphony.symphony_lite_api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

class SecurityHeadersTests extends ApiTest {

    @ParameterizedTest
    @ValueSource(strings = {"/api/health", "/api/spaces", "/api/users/me", "/index.html"})
    @DisplayName("REQ-API-008 la API y la web responden con las cabeceras de seguridad")
    void everyResponseHasTheSecurityHeaders(String path) throws Exception {
        mvc.perform(get(path))
                .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")))
                .andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(header().string("Permissions-Policy", containsString("camera=()")))
                .andExpect(header().string("Permissions-Policy", containsString("microphone=()")))
                .andExpect(header().string("Permissions-Policy", containsString("geolocation=()")))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"));
    }

    @org.junit.jupiter.api.Test
    @DisplayName("REQ-WEB-009 la política de contenido solo permite conectar con PostHog fuera de Symphony")
    void contentPolicyAllowsOnlyPostHog() throws Exception {
        mvc.perform(get("/index.html"))
                .andExpect(header().string("Content-Security-Policy",
                        containsString("connect-src 'self' https://us.i.posthog.com;")))
                .andExpect(header().string("Content-Security-Policy", containsString("script-src 'self';")));
    }
}
