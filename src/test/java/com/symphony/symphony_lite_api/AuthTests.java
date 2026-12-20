package com.symphony.symphony_lite_api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthTests extends ApiTest {

    @Test
    @DisplayName("REQ-AUTH-001 el registro responde 201 con token y el usuario, sin la contraseña")
    void registerReturnsTokenWithoutPassword() throws Exception {
        long n = nextNumber();
        register("ana" + n, "ana" + n + "@example.com", PASSWORD)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value(not(emptyOrNullString())))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresAt").value(not(emptyOrNullString())))
                .andExpect(jsonPath("$.user.username").value("ana" + n))
                .andExpect(jsonPath("$.user.email").value("ana" + n + "@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.user.password").doesNotExist());
    }

    @ParameterizedTest
    @ValueSource(strings = {"xxxxxxx", "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx",
            "ñññññññññññññññññññññññññññññññññññññ"})
    @DisplayName("REQ-AUTH-001 una contraseña de menos de 8 caracteres o de más de 72 bytes responde 400")
    void passwordOutOfRangeIsBadRequest(String password) throws Exception {
        long n = nextNumber();
        register("musician" + n, "musician" + n + "@example.com", password)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("password")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"xxxxxxxx", "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx",
            "ññññññññññññññññññññññññññññññññññññ"})
    @DisplayName("REQ-AUTH-001 una contraseña de 8 caracteres o de 72 bytes, también con caracteres multibyte, se acepta")
    void passwordAtBoundsIsAccepted(String password) throws Exception {
        long n = nextNumber();
        register("musician" + n, "musician" + n + "@example.com", password)
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("REQ-AUTH-002 el login con credenciales correctas devuelve un token que identifica al usuario")
    void loginReturnsTokenOfTheUser() throws Exception {
        Session user = register();

        String json = login(user.email(), PASSWORD)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String token = JsonPath.read(json, "$.token");
        mvc.perform(get("/api/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.id()))
                .andExpect(jsonPath("$.username").value(user.username()));
    }

    @Test
    @DisplayName("REQ-AUTH-002 un email desconocido y una contraseña incorrecta responden 401 con el mismo mensaje")
    void badCredentialsAreUnauthorizedWithSameMessage() throws Exception {
        Session user = register();

        String wrongPassword = login(user.email(), "wrong-password")
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();
        String unknownEmail = login("nobody" + nextNumber() + "@example.com", PASSWORD)
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        String wrongPasswordMessage = JsonPath.read(wrongPassword, "$.message");
        String unknownEmailMessage = JsonPath.read(unknownEmail, "$.message");
        assertThat(wrongPasswordMessage).isEqualTo(unknownEmailMessage);
    }

    @Test
    @DisplayName("REQ-AUTH-003 una petición protegida sin token responde 401 con el formato de error")
    void missingTokenIsUnauthorized() throws Exception {
        mvc.perform(post("/api/spaces/{spaceId}/join", createSpace()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("REQ-AUTH-003 un token inválido responde 401")
    void invalidTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/api/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer not-a-valid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("REQ-AUTH-003 un token caducado responde 401")
    void expiredTokenIsUnauthorized() throws Exception {
        Instant start = Instant.parse("2034-01-01T00:00:00Z");
        CLOCK.set(start);
        Session user = register();
        CLOCK.set(start.plus(Duration.ofHours(2)));

        mvc.perform(get("/api/users/me").header(HttpHeaders.AUTHORIZATION, user.bearer()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("REQ-AUTH-003 crear un space sin token responde 401 con el formato de error")
    void createSpaceWithoutTokenIsUnauthorized() throws Exception {
        mvc.perform(post("/api/spaces").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Band\",\"description\":\"Rehearsals\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("REQ-AUTH-003 /api/users/me devuelve el usuario del token")
    void meReturnsTokenUser() throws Exception {
        Session user = register();

        mvc.perform(get("/api/users/me").header(HttpHeaders.AUTHORIZATION, user.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.id()))
                .andExpect(jsonPath("$.email").value(user.email()));
    }

    @Test
    @DisplayName("REQ-AUTH-004 health y las lecturas de spaces no piden token")
    void publicRoutesDoNotNeedToken() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk());
        mvc.perform(get("/api/spaces/top")).andExpect(status().isOk());
        mvc.perform(get("/api/spaces/trending").param("hours", "24")).andExpect(status().isOk());
        mvc.perform(get("/api/spaces")).andExpect(status().isOk());
        mvc.perform(get("/api/catalog")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("REQ-AUTH-004 las rutas públicas ignoran un token inválido")
    void publicRoutesIgnoreInvalidToken() throws Exception {
        mvc.perform(get("/api/spaces/top").header(HttpHeaders.AUTHORIZATION, "Bearer not-a-valid-token"))
                .andExpect(status().isOk());
        long n = nextNumber();
        String body = "{\"username\":\"late" + n + "\",\"email\":\"late" + n + "@example.com\",\"password\":\"" + PASSWORD + "\"}";
        mvc.perform(post("/api/auth/register").header(HttpHeaders.AUTHORIZATION, "Bearer not-a-valid-token")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    @ParameterizedTest
    @ValueSource(strings = {"a", "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx"})
    @DisplayName("REQ-AUTH-001 un username de menos de 2 o de más de 40 caracteres responde 400")
    void usernameOutOfRangeIsBadRequest(String username) throws Exception {
        register(username, "musician" + nextNumber() + "@example.com", PASSWORD)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("username")));
    }

    @Test
    @DisplayName("REQ-AUTH-001 un email de más de 254 caracteres responde 400")
    void longEmailIsBadRequest() throws Exception {
        String domain = (("x".repeat(60) + ".").repeat(3)) + "example.com";
        String local = ("u" + nextNumber() + "x".repeat(60)).substring(0, 255 - 1 - domain.length());
        register("musician" + nextNumber(), local + "@" + domain, PASSWORD)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("email")));
    }

    @Test
    @DisplayName("REQ-AUTH-005 tras 5 fallos el login con ese email responde 429 con Retry-After, también con la contraseña correcta")
    void repeatedFailuresLockTheEmail() throws Exception {
        Session user = register();
        for (int i = 0; i < 5; i++) {
            login(user.email(), "wrong-password").andExpect(status().isUnauthorized());
        }

        String retryAfter = login(user.email(), PASSWORD)
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(not(emptyOrNullString())))
                .andReturn().getResponse().getHeader(HttpHeaders.RETRY_AFTER);
        assertThat(Long.parseLong(retryAfter)).isBetween(1L, 900L);
    }

    @Test
    @DisplayName("REQ-AUTH-005 el bloqueo acaba cuando el fallo más antiguo sale de la ventana de 15 minutos")
    void lockEndsAfterTheWindow() throws Exception {
        Session user = register();
        for (int i = 0; i < 5; i++) {
            login(user.email(), "wrong-password").andExpect(status().isUnauthorized());
        }
        login(user.email(), PASSWORD).andExpect(status().isTooManyRequests());

        CLOCK.set(CLOCK.instant().plus(Duration.ofMinutes(15)).plusSeconds(1));

        login(user.email(), PASSWORD).andExpect(status().isOk());
    }

    @Test
    @DisplayName("REQ-AUTH-005 un login correcto borra los fallos de ese email")
    void successClearsTheFailures() throws Exception {
        Session user = register();
        for (int i = 0; i < 4; i++) {
            login(user.email(), "wrong-password").andExpect(status().isUnauthorized());
        }
        login(user.email(), PASSWORD).andExpect(status().isOk());

        for (int i = 0; i < 4; i++) {
            login(user.email(), "wrong-password").andExpect(status().isUnauthorized());
        }
        login(user.email(), PASSWORD).andExpect(status().isOk());
    }

    @Test
    @DisplayName("REQ-AUTH-005 un email bloqueado no bloquea a otro, aunque solo cambien las mayúsculas")
    void lockedEmailDoesNotLockAnother() throws Exception {
        Session user = register();
        long n = nextNumber();
        register("other" + n, user.email().toUpperCase(), PASSWORD).andExpect(status().isCreated());
        for (int i = 0; i < 5; i++) {
            login(user.email(), "wrong-password").andExpect(status().isUnauthorized());
        }
        login(user.email(), PASSWORD).andExpect(status().isTooManyRequests());

        login(user.email().toUpperCase(), PASSWORD).andExpect(status().isOk());
        login(user.email(), PASSWORD).andExpect(status().isTooManyRequests());
    }

    @Test
    @DisplayName("REQ-AUTH-006 un registro con el campo trampa website relleno responde 400 y no crea el usuario")
    void honeypotRejectsTheRegistration() throws Exception {
        long n = nextNumber();
        String body = "{\"username\":\"bot" + n + "\",\"email\":\"bot" + n + "@example.com\",\"password\":\""
                + PASSWORD + "\",\"website\":\"http://spam.example\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("website")));

        login("bot" + n + "@example.com", PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("REQ-AUTH-006 un registro con website vacío se acepta")
    void emptyHoneypotIsAccepted() throws Exception {
        long n = nextNumber();
        String body = "{\"username\":\"ana" + n + "\",\"email\":\"ana" + n + "@example.com\",\"password\":\""
                + PASSWORD + "\",\"website\":\"\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    private ResultActions login(String email, String password) throws Exception {
        String body = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
