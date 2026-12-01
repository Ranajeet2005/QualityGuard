package com.qualityguard.api;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class HealthApiTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "http://localhost:8080";
    }

    @Test
    void healthApiShouldReturn200() {
        given()
        .when()
            .get("/api/health")
        .then()
            .statusCode(200)
            .body("project", equalTo("QualityGuard"))
            .body("status", equalTo("running"))
            .body("message", equalTo("Backend API is ready"));
    }
}
