package com.api.tests;

import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductsApiTest extends BaseTest {
    static String createdId;

    @Test
    @Order(1)
    @DisplayName("Add a new product with valid data")
    public void addProduct() {
        Response response = given().spec(spec)
                .body("{\"title\":\"Wireless Mouse\",\"price\":29.99,\"description\":\"Ergonomic wireless mouse\",\"category\":\"electronics\",\"image\":\"https://example.com/mouse.jpg\"}")
                .post("/products");
        response.then().statusCode(201)
                .body("id", notNullValue())
                .body("title", equalTo("Wireless Mouse"))
                .body("price", equalTo(29.99f));
        createdId = response.jsonPath().getString("id");
    }

    @Test
    @Order(2)
    @DisplayName("Get all products")
    public void getAllProducts() {
        given().spec(spec)
                .get("/products")
                .then().statusCode(200)
                .body("$", hasSize(greaterThan(0)))
                .body("id", everyItem(notNullValue()))
                .body("title", everyItem(notNullValue()));
    }

    @Test
    @Order(3)
    @DisplayName("POST /products with empty body should handle gracefully")
    public void addProduct_emptyBody() {
        given().spec(spec)
                .body("{}")
                .post("/products")
                .then().statusCode(201);
    }

    @Test
    @Order(4)
    @DisplayName("POST /products with invalid field types should handle gracefully")
    public void addProduct_invalidTypes() {
        given().spec(spec)
                .body("{\"title\":12345,\"price\":\"not-a-number\",\"description\":true}")
                .post("/products")
                .then().statusCode(201);
    }

    @Test
    @Order(5)
    @DisplayName("POST /products with special characters in fields")
    public void addProduct_specialChars() {
        given().spec(spec)
                .body("{\"title\":\"Test <script>alert(1)</script>\",\"price\":0,\"description\":\"O'Reilly & Sons \\\"quoted\\\"\"}")
                .post("/products")
                .then().statusCode(anyOf(is(200), is(201), is(400), is(404)));
    }
}