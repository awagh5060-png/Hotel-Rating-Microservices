package com.example.Gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest
@AutoConfigureWebTestClient
class AuthTest {

    @Autowired WebTestClient client;

    private String token(String username, String password) {
        return client.post().uri("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")
                .exchange().expectStatus().isOk()
                .expectBody(AuthController.TokenResponse.class)
                .returnResult().getResponseBody().token();
    }

    @Test
    void wrongPasswordIsRejected() {
        client.post().uri("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"username\":\"admin\",\"password\":\"nope\"}")
                .exchange().expectStatus().isUnauthorized()
                .expectBody().jsonPath("$.success").isEqualTo(false);
    }

    @Test
    void emptyLoginIsAValidationError() {
        client.post().uri("/auth/login").contentType(MediaType.APPLICATION_JSON).bodyValue("{}")
                .exchange().expectStatus().isBadRequest()
                .expectBody().jsonPath("$.fieldErrors.username").exists();
    }

    @Test
    void routesNeedAToken() {
        client.get().uri("/hotel").exchange().expectStatus().isUnauthorized()
                .expectBody().jsonPath("$.success").isEqualTo(false);
        client.get().uri("/hotel").header("Authorization", "Bearer garbage")
                .exchange().expectStatus().isUnauthorized();
    }

    @Test
    void onlyAdminMayWrite() {
        client.post().uri("/hotel").header("Authorization", "Bearer " + token("user", "user-pass"))
                .exchange().expectStatus().isForbidden()
                .expectBody().jsonPath("$.success").isEqualTo(false);
        // Admin passes security; with no service registered the gateway itself answers 503.
        client.post().uri("/hotel/x").header("Authorization", "Bearer " + token("admin", "admin-pass"))
                .exchange().expectStatus().value(status -> org.assertj.core.api.Assertions.assertThat(status).isNotIn(401, 403));
    }
}
