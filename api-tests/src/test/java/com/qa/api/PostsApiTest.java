package com.qa.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.module.jsv.JsonSchemaValidator;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;

public class PostsApiTest {

    @BeforeClass
    public void setUp() {
        RestAssured.baseURI = ApiConfig.baseUrl();
    }

    @Test(description = "GET an existing post returns 200 and the expected fields")
    public void getPostReturnsExpectedFields() {
        given()
                .accept(ContentType.JSON)
        .when()
                .get("/posts/1")
        .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(1))
                .body("userId", equalTo(1))
                .body("title", not(emptyOrNullString()))
                .body("body", not(emptyOrNullString()));
    }

    @Test(description = "GET an existing post matches the JSON schema (field types)")
    public void getPostMatchesSchema() {
        given()
                .accept(ContentType.JSON)
        .when()
                .get("/posts/1")
        .then()
                .statusCode(200)
                .body("id", instanceOf(Integer.class))
                .body("title", instanceOf(String.class))
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test(description = "POST a valid payload returns 201 and echoes the data with a new id")
    public void createPostReturnsCreated() {
        Map<String, Object> payload = Map.of(
                "title", "Quarterly budget review",
                "body", "Expense totals reconciled",
                "userId", 7);

        given()
                .contentType(ContentType.JSON)
                .body(payload)
        .when()
                .post("/posts")
        .then()
                .statusCode(201)
                .body("title", equalTo("Quarterly budget review"))
                .body("body", equalTo("Expense totals reconciled"))
                .body("userId", equalTo(7))
                .body("id", greaterThan(0));
    }

    @Test(description = "GET a post that does not exist returns 404 and an empty body")
    public void getMissingPostReturnsNotFound() {
        given()
                .accept(ContentType.JSON)
        .when()
                .get("/posts/99999")
        .then()
                .statusCode(404)
                .body("size()", equalTo(0));
    }

    @Test(description = "Filtering by userId returns only that user's posts")
    public void filterPostsByUserId() {
        given()
                .queryParam("userId", 1)
        .when()
                .get("/posts")
        .then()
                .statusCode(200)
                .body("$", hasSize(10))
                .body("userId", org.hamcrest.Matchers.everyItem(equalTo(1)));
    }
}
