package com.practice.solved.api;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

// Import most WireMock helpers, but NOT equalTo — it collides with Hamcrest's.
// We use WireMock.equalTo(...) explicitly for request-matching below.
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

/**
 * E2E API testing without hitting a real service.
 *
 * <p>WireMock starts an in-process HTTP server, you stub the responses you
 * want, and your test code makes real HTTP calls against it. This is how
 * you test:
 *   - Error paths your real API rarely produces (500s, malformed JSON, slow responses)
 *   - Retry logic against a controlled failure sequence
 *   - Contract changes ("what happens when this field is missing")
 *
 * <p>In a senior QE interview, knowing when to use WireMock vs. real backends
 * is a strong signal. Rule of thumb: smoke against real, exhaust against stubs.
 */
@DisplayName("Order API (stubbed with WireMock)")
class OrderApiWireMockTest {

    static WireMockServer wireMock;

    @BeforeAll
    static void startServer() {
        wireMock = new WireMockServer(options().dynamicPort());
        wireMock.start();
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = wireMock.port();
    }

    @AfterAll
    static void stopServer() {
        wireMock.stop();
    }

    @BeforeEach
    void reset() {
        wireMock.resetAll();
    }

    @Test
    @DisplayName("Returns order details when backend responds 200")
    void happyPath() {
        wireMock.stubFor(get(urlEqualTo("/orders/42"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                    {"id": 42, "status": "SHIPPED", "total": 199.95}
                    """)));

        given()
            .when()
                .get("/orders/42")
            .then()
                .statusCode(200)
                .body("id", equalTo(42))
                .body("status", equalTo("SHIPPED"))
                .body("total", equalTo(199.95f));
    }

    @Test
    @DisplayName("Surfaces 503 from upstream cleanly")
    void upstreamUnavailable() {
        wireMock.stubFor(get(urlEqualTo("/orders/42"))
            .willReturn(aResponse().withStatus(503)));

        given()
            .when()
                .get("/orders/42")
            .then()
                .statusCode(503);
    }

    @Test
    @DisplayName("Verifies request body and headers sent by client")
    void verifyRequestShape() {
        wireMock.stubFor(post(urlEqualTo("/orders"))
            .willReturn(aResponse().withStatus(201).withBody("{\"id\": 1}")));

        given()
            .contentType(ContentType.JSON)
            .header("X-Idempotency-Key", "abc-123")
            .body("{\"item\": \"book\", \"qty\": 2}")
        .when()
            .post("/orders")
        .then()
            .statusCode(201);

        // Now verify the client sent what we expected
        wireMock.verify(postRequestedFor(urlEqualTo("/orders"))
            .withHeader("Content-Type", containing("application/json"))
            .withHeader("X-Idempotency-Key", WireMock.equalTo("abc-123"))
            .withRequestBody(matchingJsonPath("$.item", WireMock.equalTo("book")))
            .withRequestBody(matchingJsonPath("$.qty", WireMock.equalTo("2"))));
    }

    @Test
    @DisplayName("Simulates slow backend for timeout testing")
    void slowBackend() {
        wireMock.stubFor(get(urlEqualTo("/orders/42"))
            .willReturn(aResponse()
                .withStatus(200)
                .withFixedDelay(50)  // bump to 5000 to test real timeouts
                .withBody("{\"id\": 42}")));

        long start = System.currentTimeMillis();
        given().when().get("/orders/42").then().statusCode(200);
        long elapsed = System.currentTimeMillis() - start;

        org.assertj.core.api.Assertions.assertThat(elapsed).isGreaterThanOrEqualTo(50);
    }
}
