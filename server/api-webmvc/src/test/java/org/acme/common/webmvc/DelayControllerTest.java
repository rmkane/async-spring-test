package org.acme.common.webmvc;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class DelayControllerTest {

    @Autowired
    RestTestClient client;

    @ParameterizedTest
    @CsvSource({
            "/api/delay/blocking, http-nio",
            "/api/delay/virtual-threads, virtual-",
            "/api/delay/non-blocking, delay-timer-"
    })
    void returnsTimings(String path, String threadPrefix) {
        client.post().uri(path)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"timeoutMs\":50}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.requestedTimeoutMs").isEqualTo(50)
                .jsonPath("$.timeIn").exists()
                .jsonPath("$.timeOut").exists()
                .jsonPath("$.processingTimeMs").value(Long.class, ms -> assertThat(ms).isGreaterThanOrEqualTo(50))
                .jsonPath("$.thread").value(String.class, t -> assertThat(t).startsWith(threadPrefix));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/delay/blocking", "/api/delay/virtual-threads", "/api/delay/non-blocking"})
    void rejectsNegativeTimeout(String path) {
        client.post().uri(path)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"timeoutMs\":-1}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.detail").value(String.class, d -> assertThat(d).contains("timeoutMs"));
    }

    @Test
    void allowsCrossOriginPreflight() {
        client.options().uri("/api/delay/non-blocking")
                .header("Origin", "http://localhost:4173")
                .header("Access-Control-Request-Method", "POST")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("Access-Control-Allow-Origin", "*");
    }
}
