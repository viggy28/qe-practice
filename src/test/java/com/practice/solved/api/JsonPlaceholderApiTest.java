package com.practice.solved.api;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

/**
 * End-to-end API tests against a real public API.
 *
 * <p>Demonstrates the RestAssured given-when-then DSL and what kinds of
 * assertions belong at the E2E layer: status codes, schema shape, header
 * presence, and a small sample of values. Avoid asserting on every field
 * value — E2E tests should validate contract, not duplicate unit tests.
 *
 * <p>Disable with {@code @Disabled} if you don't have internet during practice.
 */
@DisplayName("JSONPlaceholder API")
class JsonPlaceholderApiTest {

    @BeforeAll
    static void setUp() {
        baseURI = "https://jsonplaceholder.typicode.com";
        // Enable to see request/response when a test fails
        // enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Nested
    @DisplayName("GET /users/{id}")
    class GetUser {

        @Test
        @DisplayName("Returns 200 with expected schema for valid id")
        void getUserHappyPath() {
            given()
                .when()
                    .get("/users/1")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("id", equalTo(1))
                    .body("name", not(emptyOrNullString()))
                    .body("email", matchesPattern(".+@.+\\..+"))
                    .body("address.geo.lat", notNullValue())
                    .body("address.geo.lng", notNullValue())
                    .body("company.name", not(emptyOrNullString()));
        }

        @Test
        @DisplayName("Returns 404 for unknown id")
        void getUnknownUser() {
            given()
                .when()
                    .get("/users/99999")
                .then()
                    .statusCode(404);
        }
    }

    @Nested
    @DisplayName("GET /users")
    class ListUsers {

        @Test
        @DisplayName("Returns non-empty list with consistent shape")
        void listAllUsers() {
            given()
                .when()
                    .get("/users")
                .then()
                    .statusCode(200)
                    .body("size()", greaterThan(0))
                    .body("[0].id", notNullValue())
                    .body("findAll { it.email != null }.size()",
                          equalTo(10)); // all 10 users have emails
        }
    }

    @Nested
    @DisplayName("POST /posts")
    class CreatePost {

        @Test
        @DisplayName("Creates a post and echoes back fields with assigned id")
        void createPost() {
            String body = """
                {
                    "title": "QE practice",
                    "body": "testing E2E flows",
                    "userId": 1
                }
                """;

            given()
                .contentType(ContentType.JSON)
                .body(body)
            .when()
                .post("/posts")
            .then()
                .statusCode(201)
                .body("title", equalTo("QE practice"))
                .body("userId", equalTo(1))
                .body("id", notNullValue());
        }
    }
}
