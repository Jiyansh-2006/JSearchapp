package com.jsearch.search;

import com.jsearch.search.entity.ApiKey;
import com.jsearch.search.entity.Document;
import com.jsearch.search.entity.User;
import com.jsearch.search.repository.ApiKeyRepository;
import com.jsearch.search.repository.DocumentRepository;
import com.jsearch.search.repository.UserRepository;
import com.jsearch.search.service.ApiKeyService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class SearchApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApiKeyRepository apiKeyRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private ApiKeyService apiKeyService;

    private final HttpClient httpClient =
            HttpClient.newHttpClient();

    private User testUser;

    private ApiKey testApiKey;

    private String rawApiKey;

    @BeforeEach
    void setUp() {

        /*
         * ---------------------------------------------------------
         * CREATE TEST USER
         * ---------------------------------------------------------
         */

        testUser = new User();

        testUser.setUsername(
                "integration-test-user-"
                        + System.currentTimeMillis()
        );

        testUser.setPasswordHash(
                "test-password"
        );

        testUser.setRole(
                "USER"
        );

        /*
         * IMPORTANT:
         * created_at is NOT NULL in the database.
         */
        testUser.setCreatedAt(
                LocalDateTime.now()
        );

        testUser = userRepository.save(
                testUser
        );


        /*
         * ---------------------------------------------------------
         * CREATE TEST API KEY
         * ---------------------------------------------------------
         *
         * Use the real ApiKeyService so the test exercises the
         * actual API-key generation and persistence logic.
         */

        rawApiKey =
                apiKeyService.createApiKey(
                        testUser.getId(),
                        100
                );


        /*
         * Fetch the persisted API key.
         */

        testApiKey =
                apiKeyRepository
                        .findByUserId(
                                testUser.getId()
                        )
                        .stream()
                        .findFirst()
                        .orElseThrow(
                                () ->
                                        new IllegalStateException(
                                                "Test API key was not created"
                                        )
                        );


        /*
         * ---------------------------------------------------------
         * CREATE TEST DOCUMENT
         * ---------------------------------------------------------
         */

        Document document =
                new Document();

        document.setUrl(
                "https://integration-test.example.com/java"
        );

        document.setTitle(
                "Java Integration Test"
        );

        document.setContent(
                "Java is a programming language used to build "
                        + "applications and backend systems."
        );

        document.setUrlHash(
                "integration-test-java-url-hash-"
                        + System.currentTimeMillis()
        );

        document.setChecksum(
                "integration-test-java-checksum-"
                        + System.currentTimeMillis()
        );

        document.setCrawledAt(
                LocalDateTime.now()
        );

        documentRepository.save(
                document
        );
    }


    @AfterEach
    void tearDown() {

        /*
         * ---------------------------------------------------------
         * DELETE TEST API KEY
         * ---------------------------------------------------------
         */

        if (
                testApiKey != null
                        && testApiKey.getId() != null
        ) {

            apiKeyRepository.deleteById(
                    testApiKey.getId()
            );
        }


        /*
         * ---------------------------------------------------------
         * DELETE TEST USER
         * ---------------------------------------------------------
         */

        if (
                testUser != null
                        && testUser.getId() != null
        ) {

            userRepository.deleteById(
                    testUser.getId()
            );
        }


        /*
         * ---------------------------------------------------------
         * DELETE TEST DOCUMENTS
         * ---------------------------------------------------------
         */

        documentRepository
                .findAll()
                .stream()
                .filter(
                        document ->
                                document.getUrl() != null
                                        && document
                                        .getUrl()
                                        .contains(
                                                "integration-test.example.com"
                                        )
                )
                .forEach(
                        document -> {

                            if (
                                    document.getId() != null
                            ) {

                                documentRepository
                                        .deleteById(
                                                document.getId()
                                        );
                            }
                        }
                );
    }


    /*
     * ============================================================
     * TEST 1
     * ============================================================
     *
     * Valid API key should allow access to search API.
     */

    @Test
    void shouldAllowSearchWithValidApiKey()
            throws Exception {

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        getSearchUrl(
                                                "java"
                                        )
                                )
                        )
                        .header(
                                "X-API-Key",
                                rawApiKey
                        )
                        .GET()
                        .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers
                                .ofString()
                );

        assertEquals(
                200,
                response.statusCode()
        );

        assertNotNull(
                response.body()
        );
    }


    /*
     * ============================================================
     * TEST 2
     * ============================================================
     *
     * Missing API key should return 401.
     */

    @Test
    void shouldRejectSearchWithoutApiKey()
            throws Exception {

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        getSearchUrl(
                                                "java"
                                        )
                                )
                        )
                        .GET()
                        .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers
                                .ofString()
                );

        assertEquals(
                401,
                response.statusCode()
        );

        assertNotNull(
                response.body()
        );

        assertTrue(
                response.body().contains(
                        "Authentication required"
                )
        );
    }


    /*
     * ============================================================
     * TEST 3
     * ============================================================
     *
     * Invalid API key should return 401.
     */

    @Test
    void shouldRejectSearchWithInvalidApiKey()
            throws Exception {

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        getSearchUrl(
                                                "java"
                                        )
                                )
                        )
                        .header(
                                "X-API-Key",
                                "invalid-api-key"
                        )
                        .GET()
                        .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers
                                .ofString()
                );

        assertEquals(
                401,
                response.statusCode()
        );

        assertNotNull(
                response.body()
        );

        assertTrue(
                response.body().contains(
                        "Invalid or revoked API key"
                )
        );
    }


    /*
     * ============================================================
     * TEST 4
     * ============================================================
     *
     * Revoked API key should no longer work.
     */

    @Test
    void shouldRejectSearchWhenApiKeyIsRevoked()
            throws Exception {

        /*
         * Revoke the API key first.
         */

        apiKeyService.revoke(
                testApiKey.getId()
        );


        /*
         * Try using the revoked key.
         */

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        getSearchUrl(
                                                "java"
                                        )
                                )
                        )
                        .header(
                                "X-API-Key",
                                rawApiKey
                        )
                        .GET()
                        .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers
                                .ofString()
                );

        assertEquals(
                401,
                response.statusCode()
        );

        assertNotNull(
                response.body()
        );

        assertTrue(
                response.body().contains(
                        "Invalid or revoked API key"
                )
        );
    }


    /*
     * ============================================================
     * TEST 5
     * ============================================================
     *
     * Valid request should contain rate-limit headers.
     */

    @Test
    void shouldReturnRateLimitHeaders()
            throws Exception {

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        getSearchUrl(
                                                "java"
                                        )
                                )
                        )
                        .header(
                                "X-API-Key",
                                rawApiKey
                        )
                        .GET()
                        .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers
                                .ofString()
                );

        assertEquals(
                200,
                response.statusCode()
        );

        String limit =
                response.headers()
                        .firstValue(
                                "X-RateLimit-Limit"
                        )
                        .orElse(null);

        String remaining =
                response.headers()
                        .firstValue(
                                "X-RateLimit-Remaining"
                        )
                        .orElse(null);

        assertNotNull(
                limit
        );

        assertNotNull(
                remaining
        );

        assertEquals(
                "100",
                limit
        );

        assertTrue(
                Integer.parseInt(
                        remaining
                ) >= 0
        );
    }


    /*
     * ============================================================
     * TEST 6
     * ============================================================
     *
     * Search API should accept pagination parameters.
     */

    @Test
    void shouldRespectCustomPagination()
            throws Exception {

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        getSearchUrl(
                                                "java",
                                                0,
                                                10
                                        )
                                )
                        )
                        .header(
                                "X-API-Key",
                                rawApiKey
                        )
                        .GET()
                        .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers
                                .ofString()
                );

        assertEquals(
                200,
                response.statusCode()
        );

        assertNotNull(
                response.body()
        );
    }


    /*
     * ============================================================
     * HELPER METHODS
     * ============================================================
     */

    private String getSearchUrl(
            String query
    ) {

        return "http://localhost:"
                + port
                + "/api/v1/search?q="
                + query;
    }


    private String getSearchUrl(
            String query,
            int page,
            int size
    ) {

        return "http://localhost:"
                + port
                + "/api/v1/search?q="
                + query
                + "&page="
                + page
                + "&size="
                + size;
    }
}