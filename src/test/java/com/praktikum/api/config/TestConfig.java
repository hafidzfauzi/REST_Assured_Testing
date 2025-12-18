package com.praktikum.api.config;

/**
 * Configuration class untuk menyimpan semua constants dan configuration values.
 * Digunakan oleh semua test classes untuk menjaga consistency.
 */
public class TestConfig {

    // =======================
    // Base URL untuk API Testing
    // =======================
    // Public API (no authentication)
    public static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    // API alternatif yang butuh authentication (optional)
    public static final String REQRES_BASE_URL = "https://reqres.in/api/";


    // =======================
    // API Key untuk ReqRes (jika diperlukan)
    // =======================
    public static final String API_KEY = "reqres-free-v1";
    public static final String API_KEY_HEADER = "X-API-Key";


    // =======================
    // Test Data Constants (Static Data)
    // =======================
    public static final String VALID_EMAIL = "eve.holt@reqres.in";
    public static final String VALID_PASSWORD = "cityslicka";

    public static final String INVALID_EMAIL = "invalid@test.com";
    public static final String INVALID_PASSWORD = "wrongPass123";


    // =======================
    // Performance Threshold (Response Times)
    // =======================
    public static final long MAX_RESPONSE_TIME = 3000L;       // Allowed max response time (3s)
    public static final long ACCEPTABLE_RESPONSE_TIME = 1000L; // Preferred response time (1s)


    // =======================
    // JSON Schema locations (if using schema validation)
    // =======================
    public static final String USERS_SCHEMA_PATH = "schemas/users-schema.json";
    public static final String USER_SCHEMA_PATH = "schemas/user-schema.json";
    public static final String LOGIN_SCHEMA_PATH = "schemas/login-schema.json";
}
