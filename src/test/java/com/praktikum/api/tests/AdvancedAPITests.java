package com.praktikum.api.tests;

import com.praktikum.api.utils.TestDataGenerator;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Test class untuk advanced API testing scenarios
 * Mencakup data-driven testing, negative testing, performance testing, dll.
 */
public class AdvancedAPITests extends BaseTest {

    /**
     * Setup method untuk setiap test
     */
    @BeforeMethod
    public void setupMethod() {
        useJSONPlaceholderAPI(); // Gunakan JSONPlaceholder sebagai default
    }

    /**
     * Test untuk validate response headers
     * Penting untuk security, caching, dan content negotiation
     */
    @Test
    public void testResponseHeadersValidation() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/users/1")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .header("Content-Type", containsString("application/json")) // Validate JSON content type
                .header("Server", not(emptyOrNullString()))                 // Server info exists
                .header("X-Powered-By", not(emptyOrNullString()))           // Tech stack header
                .header("Content-Encoding", equalTo("gzip"));               // Compression
    }

    /**
     * Performance test untuk mengukur response time
     * Validates API performance under normal conditions
     */
    @Test
    public void testResponseTimePerformance() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/users")
                .then()
                .statusCode(200)
                .time(lessThan(3000L)); // Response < 3 detik
    }

    /**
     * DataProvider untuk provide multiple user IDs
     * @return Array of user IDs untuk data-driven testing
     */
    @DataProvider(name = "validUserIds")
    public Object[][] provideValidUserIds() {
        return new Object[][]{
                {1}, {2}, {3}, {4}, {5}
        };
    }

    /**
     * Data-driven test menggunakan TestNG DataProvider
     * Test multiple scenarios dengan different input data
     */
    @Test(dataProvider = "validUserIds")
    public void testMultipleUsersWithDataProvider(int userId) {
        given()
                .contentType(ContentType.JSON)
                .pathParam("id", userId)         // Dynamic user ID dari DataProvider
                .when()
                .get("/users/{id}")
                .then()
                .statusCode(200)
                .body("id", equalTo(userId))                            // ID sesuai input
                .body("name", not(emptyOrNullString()))                // Nama ada
                .body("email", not(emptyOrNullString()))               // Email ada
                .body("username", not(emptyOrNullString()));           // Username ada
    }

    /**
     * Test untuk pagination / filtering functionality
     * Validates API behavior dengan query parameters
     */
    @Test
    public void testPaginationFunctionality() {
        given()
                .contentType(ContentType.JSON)
                .queryParam("userId", 1)     // Filter by user ID
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))         // Non-empty response
                .body("[0].userId", equalTo(1))         // Post pertama milik user 1
                .body("[0].title", not(emptyOrNullString()))
                .body("[0].body", not(emptyOrNullString()));
    }

    /**
     * Test untuk create user menggunakan HashMap
     * Demonstrates different ways to create request body
     */
    @Test
    public void testCreateUserWithHashMap() {
        Map<String, Object> userData = new HashMap<>();
        userData.put("name", "Test User HashMap");
        userData.put("username", "testuser");
        userData.put("email", "test@example.com");

        given()
                .contentType(ContentType.JSON)
                .body(userData)                        // Pass HashMap sebagai request body
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", equalTo("Test User HashMap"))
                .body("username", equalTo("testuser"))
                .body("email", equalTo("test@example.com"))
                .body("id", notNullValue());          // ID generated
    }

    /**
     * Test untuk partial update menggunakan PATCH method
     * Validates partial resource updates
     */
    @Test
    public void testUpdateUserWithPartialData() {
        Map<String, Object> partialData = new HashMap<>();
        partialData.put("name", "Updated Name Only"); // Update hanya name

        given()
                .contentType(ContentType.JSON)
                .pathParam("id", 1)
                .body(partialData)
                .when()
                .patch("/users/{id}")
                .then()
                .statusCode(200)
                .body("name", equalTo("Updated Name Only"))
                .body("id", equalTo(1));              // ID tidak berubah
    }

    /**
     * Data-driven test dengan Java Faker generated data
     * Demonstrates dynamic test data generation
     */
    @Test
    public void testDataDrivenWithFaker() {
        // Contoh: generate 2 user berbeda
        for (int i = 0; i < 2; i++) {
            Map<String, Object> userData = TestDataGenerator.generateUserData();

            System.out.println("Generated User " + (i + 1) + ": " + userData.get("name"));

            given()
                    .contentType(ContentType.JSON)
                    .body(userData)
                    .when()
                    .post("/users")
                    .then()
                    .statusCode(201)
                    .body("name", equalTo(userData.get("name")))
                    .body("id", notNullValue());
        }
    }

    /**
     * Test untuk create user dengan Faker JSON string
     * Demonstrates different data format handling
     */
    @Test
    public void testCreateUserWithFakerJson() {
        String userJson = TestDataGenerator.generateUserJson(); // Get JSON string dari Faker
        System.out.println("Generated JSON: " + userJson);

        given()
                .contentType(ContentType.JSON)
                .body(userJson)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", not(emptyOrNullString()))
                .body("id", notNullValue());
    }

    /**
     * Negative test – Create user dengan empty body
     * Validates API behavior dengan incomplete data
     */
    @Test
    public void testCreateUserWithEmptyBody() {
        given()
                .contentType(ContentType.JSON)
                .body("{}")                  // Empty JSON object
                .when()
                .post("/users")
                .then()
                .statusCode(201);           // JSONPlaceholder masih menerima
    }

    /**
     * Negative test – Create user dengan invalid JSON
     * Validates API error handling untuk malformed requests
     */
    @Test
    public void testCreateUserWithInvalidJSON() {
        given()
                .contentType(ContentType.JSON)
                .body("invalid json")       // Invalid JSON syntax
                .when()
                .post("/users")
                .then()
                .statusCode(500);           // JSONPlaceholder mengembalikan 500
    }

    /**
     * Negative test – Get user dengan invalid ID format
     * Validates API behavior dengan invalid path parameters
     */
    @Test
    public void testGetUserWithInvalidId() {
        given()
                .contentType(ContentType.JSON)
                .pathParam("id", "invalid")   // Non-numeric ID
                .when()
                .get("/users/{id}")
                .then()
                .statusCode(404);            // Not Found untuk invalid format
    }

    /**
     * Test nested resources – Get posts for specific user
     * Validates API resource relationships
     */
    @Test
    public void testGetPostsForUser() {
        given()
                .contentType(ContentType.JSON)
                .queryParam("userId", 1)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].userId", equalTo(1))
                .body("[0].title", not(emptyOrNullString()))
                .body("[0].body", not(emptyOrNullString()));
    }

    /**
     * Negative test – Create user dengan null values
     * Validates API handling of null data
     */
    @Test
    public void testCreateUserWithNullValues() {
        Map<String, Object> userData = new HashMap<>();
        userData.put("name", null);                    // Null value
        userData.put("username", "testuser");
        userData.put("email", "test@example.com");

        given()
                .contentType(ContentType.JSON)
                .body(userData)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("username", equalTo("testuser")); // Field lain tetap tervalidasi
    }

    /**
     * Boundary test – Create user dengan very long name
     * Validates API handling of extreme data values
     */
    @Test
    public void testCreateUserWithVeryLongName() {
        Map<String, Object> userData = new HashMap<>();
        userData.put("name", "A".repeat(500));          // Very long name (500 chars)
        userData.put("username", "longuser");
        userData.put("email", "long@example.com");

        given()
                .contentType(ContentType.JSON)
                .body(userData)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("username", equalTo("longuser"));
    }
}
