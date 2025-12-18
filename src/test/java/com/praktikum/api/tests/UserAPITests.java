package com.praktikum.api.tests;

import io.restassured.http.ContentType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Test class untuk CRUD pada User API (JSONPlaceholder)
 */
public class UserAPITests extends BaseTest {

    @BeforeMethod
    public void setupMethod() {
        useJSONPlaceholderAPI(); // Pastikan menggunakan API JSONPlaceholder
    }

    // ============================================================
    // GET ALL USERS
    // ============================================================
    @Test
    public void testGetAllUsers() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/users")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", greaterThan(0))
                .body("[0].id", notNullValue())
                .body("[0].name", not(emptyOrNullString()))
                .body("[0].email", not(emptyOrNullString()))
                .body("[0].username", not(emptyOrNullString()));
    }

    // ============================================================
    // GET USER BY ID
    // ============================================================
    @Test
    public void testGetUserById() {
        given()
                .contentType(ContentType.JSON)
                .pathParam("id", 1)
                .when()
                .get("/users/{id}")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(1))
                .body("name", equalTo("Leanne Graham"))
                .body("email", equalTo("Sincere@april.biz"))
                .body("username", equalTo("Bret"));
    }

    // ============================================================
    // POST CREATE USER
    // ============================================================
    @Test
    public void testCreateUser() {
        // Request body JSON
        String requestBody = """
                {
                    "name": "John Doe",
                    "username": "johndoe",
                    "email": "john.doe@example.com",
                    "address": {
                        "street": "123 Main St",
                        "city": "Anytown"
                    },
                    "phone": "1-555-123-4567",
                    "website": "johndoe.com",
                    "company": {
                        "name": "ABC Company",
                        "catchPhrase": "Best company ever"
                    }
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .contentType(ContentType.JSON)
                .body("name", equalTo("John Doe"))
                .body("username", equalTo("johndoe"))
                .body("email", equalTo("john.doe@example.com"))
                .body("id", notNullValue()); // Validate ID generated server
    }

    // ============================================================
    // PUT UPDATE USER
    // ============================================================
    @Test
    public void testUpdateUser() {
        // Request update data
        String requestBody = """
                {
                    "name": "John Updated",
                    "username": "johnupdated",
                    "email": "john.updated@example.com"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .pathParam("id", 1) // User ID yang akan di-update
                .body(requestBody)
                .when()
                .put("/users/{id}")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("name", equalTo("John Updated"))
                .body("username", equalTo("johnupdated"))
                .body("email", equalTo("john.updated@example.com"))
                .body("id", equalTo(1)); // ID user tetap sama
    }

    // ============================================================
    // DELETE USER
    // ============================================================
    @Test
    public void testDeleteUser() {
        given()
                .contentType(ContentType.JSON)
                .pathParam("id", 1)
                .when()
                .delete("/users/{id}")
                .then()
                .statusCode(200);
    }
}
