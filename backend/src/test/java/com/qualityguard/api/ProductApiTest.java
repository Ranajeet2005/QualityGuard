package com.qualityguard.api;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class ProductApiTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "http://localhost:8080";
    }

    @Test
    void getProductsShouldReturn200() {
        given()
        .when()
            .get("/api/products")
        .then()
            .statusCode(200)
            .body("$", notNullValue());
    }

    @Test
    void searchProductsShouldReturn200() {
        given()
            .queryParam("keyword", "Laptop")
        .when()
            .get("/api/products/search")
        .then()
            .statusCode(200)
            .body("$", notNullValue());
    }

    @Test
    void addValidProductShouldReturn201() {
        String uniqueName = "QA-Laptop-" + System.currentTimeMillis();

        String requestBody = """
            {
              "name": "%s",
              "description": "Automated API test product",
              "price": 55000,
              "stock": 10,
              "category": "Electronics"
            }
            """.formatted(uniqueName);

        given()
            .contentType("application/json")
            .body(requestBody)
        .when()
            .post("/api/products")
        .then()
            .statusCode(201)
            .body("name", equalTo(uniqueName))
            .body("price", equalTo(55000));
    }
}
