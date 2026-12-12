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
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class SearchPostgreSqlIntegrationTest {

    /*
     * Force the JVM timezone to UTC.
     *
     * This prevents PostgreSQL JDBC from sending
     * "Asia/Calcutta" during connection initialization.
     */
    static {
        TimeZone.setDefault(
                TimeZone.getTimeZone("UTC")
        );
    }

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("jsearch_test")
                    .withUsername("jsearch_test")
                    .withPassword("jsearch_test_password");

    @DynamicPropertySource
    static void configureDatabase(
            DynamicPropertyRegistry registry
    ) {

        registry.add(
                "spring.datasource.url",
                POSTGRES::getJdbcUrl
        );

        registry.add(
                "spring.datasource.username",
                POSTGRES::getUsername
        );

        registry.add(
                "spring.datasource.password",
                POSTGRES::getPassword
        );

        registry.add(
                "spring.datasource.driver-class-name",
                () -> "org.postgresql.Driver"
        );

        registry.add(
                "spring.jpa.database-platform",
                () -> "org.hibernate.dialect.PostgreSQLDialect"
        );

        /*
         * Hibernate timezone.
         */
        registry.add(
                "spring.jpa.properties.hibernate.jdbc.time_zone",
                () -> "UTC"
        );

        /*
         * Flyway must use the PostgreSQL Testcontainer.
         */
        registry.add(
                "spring.flyway.url",
                POSTGRES::getJdbcUrl
        );

        registry.add(
                "spring.flyway.user",
                POSTGRES::getUsername
        );

        registry.add(
                "spring.flyway.password",
                POSTGRES::getPassword
        );

        registry.add(
                "spring.flyway.locations",
                () -> "classpath:db/migration-postgres"
        );

        /*
         * Force PostgreSQL connections to UTC.
         */
        registry.add(
                "spring.datasource.hikari.connection-init-sql",
                () -> "SET TIME ZONE 'UTC'"
        );
    }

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

    private User testUser;

    private ApiKey testApiKey;

    private String rawApiKey;

    private final HttpClient httpClient =
            HttpClient.newHttpClient();

    @BeforeEach
    void setUp() {

        /*
         * Create test user.
         */
        testUser = new User();

        testUser.setUsername(
                "postgres-test-" + System.nanoTime()
        );

        testUser.setPasswordHash(
                "test-password-hash"
        );

        testUser.setRole("USER");

        testUser.setCreatedAt(
                LocalDateTime.now()
        );

        testUser = userRepository.save(testUser);

        /*
         * IMPORTANT:
         *
         * createApiKey() returns String.
         */
        rawApiKey =
                apiKeyService.createApiKey(
                        testUser.getId(),
                        100
                );

        /*
         * Retrieve the persisted ApiKey entity so that
         * we can revoke it later in the test.
         */
        testApiKey =
                apiKeyRepository
                        .findByUserId(testUser.getId())
                        .stream()
                        .findFirst()
                        .orElseThrow(
                                () -> new IllegalStateException(
                                        "Test API key was not created"
                                )
                        );

        /*
         * Create test document.
         */
        Document document = new Document();

        document.setUrl(
                "https://postgres-test.example.com/java"
        );

        document.setUrlHash(
                "postgres-test-url-hash-"
                        + System.nanoTime()
        );

        document.setTitle(
                "Java PostgreSQL Integration Test"
        );

        document.setContent(
                "Java is a programming language used "
                        + "to build applications and backend systems."
        );

        document.setCrawledAt(
                LocalDateTime.now()
        );

        document.setChecksum(
                "postgres-test-checksum-"
                        + System.nanoTime()
        );

        documentRepository.save(document);
    }

    @AfterEach
    void tearDown() {

        /*
         * Delete API keys belonging to the test user.
         */
        if (testUser != null
                && testUser.getId() != null) {

            apiKeyRepository.deleteAll(
                    apiKeyRepository.findByUserId(
                            testUser.getId()
                    )
            );
        }

        /*
         * Delete test documents.
         */
        documentRepository
                .findAll()
                .stream()
                .filter(document ->
                        document.getUrl() != null
                                && document.getUrl()
                                .contains(
                                        "postgres-test.example.com"
                                )
                )
                .forEach(document ->
                        documentRepository.deleteById(
                                document.getId()
                        )
                );

        /*
         * Delete test user.
         */
        if (testUser != null
                && testUser.getId() != null) {

            userRepository.deleteById(
                    testUser.getId()
            );
        }
    }

    @Test
    void shouldRejectSearchWithoutApiKey()
            throws Exception {

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        getSearchUrl("java")
                                )
                        )
                        .GET()
                        .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

        assertEquals(
                401,
                response.statusCode()
        );

        assertNotNull(
                response.body()
        );
    }

    @Test
    void shouldRejectSearchWithInvalidApiKey()
            throws Exception {

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        getSearchUrl("java")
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
                        HttpResponse.BodyHandlers.ofString()
                );

        assertEquals(
                401,
                response.statusCode()
        );

        assertNotNull(
                response.body()
        );
    }

    @Test
    void shouldAllowSearchWithValidApiKey()
            throws Exception {

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        getSearchUrl("java")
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
                        HttpResponse.BodyHandlers.ofString()
                );

        assertEquals(
                200,
                response.statusCode()
        );

        assertNotNull(
                response.body()
        );
    }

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
                                                5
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
                        HttpResponse.BodyHandlers.ofString()
                );

        assertEquals(
                200,
                response.statusCode()
        );

        assertNotNull(
                response.body()
        );
    }

    @Test
    void shouldReturnRateLimitHeaders()
            throws Exception {

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        getSearchUrl("java")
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
                        HttpResponse.BodyHandlers.ofString()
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

        assertNotNull(limit);

        assertNotNull(remaining);

        assertEquals(
                "100",
                limit
        );

        assertTrue(
                Integer.parseInt(remaining) >= 0
        );
    }

    @Test
    void shouldRejectSearchWhenApiKeyIsRevoked()
            throws Exception {

        /*
         * Revoke the persisted API key.
         */
        apiKeyService.revoke(
                testApiKey.getId()
        );

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        getSearchUrl("java")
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
                        HttpResponse.BodyHandlers.ofString()
                );

        assertEquals(
                401,
                response.statusCode()
        );

        assertNotNull(
                response.body()
        );
    }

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