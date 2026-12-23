package org.acme.common.webmvc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class DelayControllerTest {

    @Autowired
    RestTestClient client;

    @Test
    void returnsTimings() {
        client.post().uri("/api/delay")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"timeoutMs\":50}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.requestedTimeoutMs").isEqualTo(50)
                .jsonPath("$.timeIn").exists()
                .jsonPath("$.timeOut").exists()
                .jsonPath("$.processingTimeMs").value(Long.class, ms -> org.assertj.core.api.Assertions.assertThat(ms).isGreaterThanOrEqualTo(50));
    }

    @Test
    void rejectsNegativeTimeout() {
        client.post().uri("/api/delay")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"timeoutMs\":-1}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.detail").value(String.class, d -> org.assertj.core.api.Assertions.assertThat(d).contains("timeoutMs"));
    }
}
