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
    @DisplayName("GET /products (getAllProducts)")
    public void getAllProducts() {
        given().spec(spec)
                .when().get("/products")
                .then().statusCode(200)
                .body("$", hasSize(greaterThan(0)))
                .body("id", everyItem(notNullValue()))
                .body("title", everyItem(notNullValue()))
                .body("price", everyItem(notNullValue()))
                .body("description", everyItem(notNullValue()))
                .body("category", everyItem(notNullValue()))
                .body("image", everyItem(notNullValue()));
    }

    @Test
    @Order(2)
    @DisplayName("POST /products (addProduct)")
    public void addProduct() {
        Response response = given().spec(spec)
                .body("{\"title\":\"Wireless Mouse\",\"price\":29.99,\"description\":\"Ergonomic wireless mouse\",\"category\":\"electronics\",\"image\":\"https://example.com/mouse.jpg\"}")
                .when().post("/products")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("title", equalTo("Wireless Mouse"))
                .body("price", equalTo(29.99f))
                .body("description", equalTo("Ergonomic wireless mouse"))
                .body("category", equalTo("electronics"))
                .body("image", equalTo("https://example.com/mouse.jpg"))
                .extract().response();
        createdId = response.jsonPath().getString("id");
    }

    @Test
    @Order(3)
    @DisplayName("GET /products (getAllProducts) after adding a product")
    public void getAllProductsAfterAdd() {
        given().spec(spec)
                .when().get("/products")
                .then().statusCode(200)
                .body("$", hasSize(greaterThan(0)))
                .body("id", everyItem(notNullValue()))
                .body("title", everyItem(notNullValue()))
                .body("price", everyItem(notNullValue()))
                .body("description", everyItem(notNullValue()))
                .body("category", everyItem(notNullValue()))
                .body("image", everyItem(notNullValue()));
    }

    @Test
    @Order(4)
    @DisplayName("POST /products (addProduct_emptyBody)")
    public void addProduct_emptyBody() {
        given().spec(spec)
                .body("{}")
                .when().post("/products")
                .then().statusCode(201);
    }

    @Test
    @Order(5)
    @DisplayName("POST /products (addProduct_invalidTypes)")
    public void addProduct_invalidTypes() {
        given().spec(spec)
                .body("{\"title\":12345,\"price\":\"not-a-number\",\"description\":true}")
                .when().post("/products")
                .then().statusCode(201);
    }

    @Test
    @Order(6)
    @DisplayName("POST /products (addProduct_specialChars)")
    public void addProduct_specialChars() {
        given().spec(spec)
                .body("{\"title\":\"Test <script>alert(1)</script>\",\"price\":0,\"description\":\"O'Reilly & Sons \\\"quoted\\\"\"}")
                .when().post("/products")
                .then().statusCode(anyOf(is(200), is(201)));
    }
}