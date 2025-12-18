package com.praktikum.api.tests;

import com.praktikum.api.config.TestConfig;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import org.testng.annotations.BeforeClass;

/**
 * Base test class yang di-extend oleh semua test classes
 * Berisi common setup dan konfigurasi untuk semua tests
 */
public class BaseTest {

    /**
     * Setup yang dijalankan sebelum seluruh test dalam class ini
     * Mengatur konfigurasi dasar REST Assured
     */
    @BeforeClass
    public void setup() {
        // Set base URL default (JSONPlaceholder)
        RestAssured.baseURI = TestConfig.BASE_URL;

        // Log request & response untuk debugging
        RestAssured.filters(
                new RequestLoggingFilter(),
                new ResponseLoggingFilter()
        );

        // Log otomatis hanya jika test gagal (lebih clean)
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        // Default headers untuk semua request
        RestAssured.requestSpecification = RestAssured.given()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");
    }

    /**
     * Helper method untuk pindah ke ReqRes API (yang memiliki fitur login)
     */
    protected void useReqResAPI() {
        RestAssured.baseURI = TestConfig.REQRES_BASE_URL;

        RestAssured.requestSpecification = RestAssured.given()
                .header(TestConfig.API_KEY_HEADER, TestConfig.API_KEY)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");
    }

    /**
     * Helper method untuk kembali ke JSONPlaceholder API
     */
    protected void useJSONPlaceholderAPI() {
        RestAssured.baseURI = TestConfig.BASE_URL;

        RestAssured.requestSpecification = RestAssured.given()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");
    }
}
