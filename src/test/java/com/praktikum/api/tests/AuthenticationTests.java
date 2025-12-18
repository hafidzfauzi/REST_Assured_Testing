package com.praktikum.api.tests;

import io.restassured.http.ContentType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Test class untuk authentication-related API endpoints (mock).
 * Menggunakan JSONPlaceholder & ReqRes sebagai proxy untuk skenario auth.
 */
public class AuthenticationTests extends BaseTest {

    /**
     * Setup method untuk memastikan menggunakan API yang tepat.
     * Default: JSONPlaceholder.
     */
    @BeforeMethod
    public void setupMethod() {
        useJSONPlaceholderAPI(); // Gunakan JSONPlaceholder untuk konsistensi
    }

    /**
     * Mock test untuk simulate successful authentication.
     * Menggunakan existing endpoint sebagai proxy untuk auth test.
     */
    @Test
    public void testSuccessfulLoginMock() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/users/1")                        // GET existing user sebagai mock login
                .then()
                .statusCode(200)                        // Response sukses
                .contentType(ContentType.JSON)
                .body("id", equalTo(1))                 // Validate user ID
                .body("name", not(emptyOrNullString())) // Validate name ada
                .body("email", not(emptyOrNullString())); // Validate email ada
    }

    /**
     * Mock test untuk simulate failed authentication.
     * Menggunakan endpoint yang tidak ada sebagai simulasi auth gagal.
     */
    @Test
    public void testFailedAuthenticationMock() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/nonexistent-endpoint") // Endpoint tidak valid
                .then()
                .statusCode(404);             // Not Found sebagai indikasi failure
    }

    /**
     * Test untuk create resource tanpa authentication.
     * Validates: behavior API tanpa auth credentials.
     */
    @Test
    public void testCreatePostWithoutAuth() {
        String postBody = """
                {
                  "title": "Test Post",
                  "body": "This is a test post without authentication",
                  "userId": 1
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(postBody)
                .when()
                .post("/posts")
                .then()
                .statusCode(201)                                // Resource created
                .body("title", equalTo("Test Post"))            // Validate title
                .body("body", containsString("test post"))      // Validate body
                .body("userId", equalTo(1))                     // Validate userId
                .body("id", notNullValue());                    // ID generated
    }

    /**
     * Test untuk simulate request dengan malformed / incomplete data.
     * JSONPlaceholder biasanya tetap menerima dan generate ID.
     */
    @Test
    public void testWithMalformedData() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"invalid\": \"data\"}")    // Data tidak sesuai schema normal
                .when()
                .post("/posts")
                .then()
                .statusCode(201)                   // JSONPlaceholder tetap create
                .body("id", notNullValue());       // Masih generate ID
    }

    /**
     * Optional test untuk cek ReqRes API availability.
     * Meng-handle beberapa kemungkinan status code.
     */
    @Test
    public void testReqResAPIAvailability() {
        try {
            // Switch ke ReqRes API
            useReqResAPI();

            given()
                    .contentType(ContentType.JSON)
                    .when()
                    .get("/users")   // GET ke ReqRes
                    .then()
                    .statusCode(anyOf(
                            equalTo(200),
                            equalTo(403),
                            equalTo(404)
                    ));  // Terima beberapa kemungkinan status
        } finally {
            // Selalu kembali ke JSONPlaceholder untuk konsistensi
            useJSONPlaceholderAPI();
        }
    }

    /**
     * Test untuk validate response headers.
     * Penting untuk aspek security & content negotiation.
     */
    @Test
    public void testResponseHeaders() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/users/1")
                .then()
                .statusCode(200)
                .header("Content-Type", containsString("application/json")) // content type
                .header("Server", not(emptyOrNullString()))                 // server info
                .header("Cache-Control", not(emptyOrNullString()));         // cache header
    }
}
