package com.jsearch.search.service;

import com.jsearch.search.entity.ApiKey;
import com.jsearch.search.entity.User;
import com.jsearch.search.repository.ApiKeyRepository;
import com.jsearch.search.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ApiKeyServiceTest {

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @Mock
    private UserRepository userRepository;

    private ApiKeyService apiKeyService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        apiKeyService =
                new ApiKeyService(
                        apiKeyRepository,
                        userRepository
                );
    }

    @Test
    void shouldGenerateRawKeyWithCorrectPrefix() {

        String rawKey = apiKeyService.generateRawKey();

        assertNotNull(rawKey);
        assertTrue(rawKey.startsWith("jsk_"));
    }

    @Test
    void shouldGenerateDifferentKeys() {

        String key1 = apiKeyService.generateRawKey();
        String key2 = apiKeyService.generateRawKey();

        assertNotEquals(key1, key2);
    }

    @Test
    void shouldHashKeyUsingSha256() {

        String rawKey = "jsk_test_key";

        String hash = apiKeyService.hashKey(rawKey);

        assertNotNull(hash);
        assertEquals(64, hash.length());

        assertEquals(
                hash,
                apiKeyService.hashKey(rawKey)
        );
    }

    @Test
    void shouldCreateAndStoreApiKey() {

        Long userId = 1L;

        User user = new User();

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(apiKeyRepository.save(any(ApiKey.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        String rawKey =
                apiKeyService.createApiKey(
                        userId,
                        200
                );

        assertNotNull(rawKey);
        assertTrue(rawKey.startsWith("jsk_"));

        verify(userRepository)
                .findById(userId);

        verify(apiKeyRepository)
                .save(any(ApiKey.class));

        verify(apiKeyRepository).save(
                argThat(apiKey ->
                        apiKey.getUser() == user
                                && apiKey.getRateLimit() == 200
                                && apiKey.getKeyHash() != null
                                && apiKey.getKeyHash().length() == 64
                                && apiKey.getCreatedAt() != null
                )
        );
    }

    @Test
    void shouldBootstrapServiceUserAndApiKey() {
        String rawKey = "jsk_render_service_key";
        String keyHash = apiKeyService.hashKey(rawKey);
        when(userRepository.findByUsername("jsearch-service"))
                .thenReturn(Optional.empty());
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(apiKeyRepository.findByKeyHash(keyHash))
                .thenReturn(Optional.empty());
        when(apiKeyRepository.save(any(ApiKey.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        apiKeyService.ensureServiceApiKey(rawKey);

        verify(userRepository).save(argThat(user ->
                "jsearch-service".equals(user.getUsername())
                        && "!".equals(user.getPasswordHash())
                        && "USER".equals(user.getRole())
                        && user.getCreatedAt() != null
        ));
        verify(apiKeyRepository).save(argThat(apiKey ->
                keyHash.equals(apiKey.getKeyHash())
                        && apiKey.getRateLimit() == 100
                        && apiKey.getCreatedAt() != null
        ));
    }

    @Test
    void shouldNotCreateDuplicateServiceApiKey() {
        String rawKey = "jsk_render_service_key";
        String keyHash = apiKeyService.hashKey(rawKey);
        ApiKey existingKey = new ApiKey();
        existingKey.setKeyHash(keyHash);
        existingKey.setRevokedAt(null);
        when(apiKeyRepository.findByKeyHash(keyHash))
                .thenReturn(Optional.of(existingKey));

        apiKeyService.ensureServiceApiKey(rawKey);

        verify(userRepository, never()).save(any(User.class));
        verify(apiKeyRepository, never()).save(any(ApiKey.class));
    }

    @Test
    void shouldNotReactivateRevokedServiceApiKey() {
        String rawKey = "jsk_revoked_service_key";
        String keyHash = apiKeyService.hashKey(rawKey);
        ApiKey revokedKey = new ApiKey();
        revokedKey.setKeyHash(keyHash);
        revokedKey.setRevokedAt(LocalDateTime.now());
        when(apiKeyRepository.findByKeyHash(keyHash))
                .thenReturn(Optional.of(revokedKey));

        assertThrows(
                IllegalStateException.class,
                () -> apiKeyService.ensureServiceApiKey(rawKey)
        );

        verify(apiKeyRepository, never()).save(any(ApiKey.class));
    }

    @Test
    void shouldRejectBlankServiceApiKey() {
        assertThrows(
                IllegalArgumentException.class,
                () -> apiKeyService.ensureServiceApiKey(" ")
        );
    }

    @Test
    void shouldUseDefaultRateLimitWhenNotProvided() {

        Long userId = 1L;

        User user = new User();

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(apiKeyRepository.save(any(ApiKey.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        apiKeyService.createApiKey(
                userId,
                null
        );

        verify(apiKeyRepository).save(
                argThat(apiKey ->
                        apiKey.getRateLimit() == 100
                )
        );
    }

    @Test
    void shouldRejectUnknownUser() {

        Long userId = 999L;

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> apiKeyService.createApiKey(
                                userId,
                                100
                        )
                );

        assertEquals(
                "User not found: 999",
                exception.getMessage()
        );

        verify(apiKeyRepository, never())
                .save(any(ApiKey.class));
    }

    @Test
    void shouldAuthenticateValidApiKey() {

        String rawKey = "jsk_valid_key";

        String keyHash =
                apiKeyService.hashKey(rawKey);

        User user = new User();
        user.setUsername("testuser");

        ApiKey apiKey = new ApiKey();
        apiKey.setKeyHash(keyHash);
        apiKey.setUser(user);
        apiKey.setRateLimit(100);

        when(apiKeyRepository.findByKeyHashAndRevokedAtIsNull(keyHash))
                .thenReturn(Optional.of(apiKey));

        Optional<ApiKey> result =
                apiKeyService.authenticate(rawKey);

        assertTrue(result.isPresent());
        assertSame(apiKey, result.get());
        assertEquals(
                "testuser",
                result.get().getUser().getUsername()
        );

        verify(apiKeyRepository)
                .findByKeyHashAndRevokedAtIsNull(keyHash);
    }

    @Test
    void shouldRejectInvalidApiKey() {

        String rawKey = "jsk_invalid_key";

        String keyHash =
                apiKeyService.hashKey(rawKey);

        when(apiKeyRepository.findByKeyHashAndRevokedAtIsNull(keyHash))
                .thenReturn(Optional.empty());

        Optional<ApiKey> result =
                apiKeyService.authenticate(rawKey);

        assertTrue(result.isEmpty());

        verify(apiKeyRepository)
                .findByKeyHashAndRevokedAtIsNull(keyHash);
    }

    @Test
    void shouldRejectBlankApiKey() {

        Optional<ApiKey> result =
                apiKeyService.authenticate("   ");

        assertTrue(result.isEmpty());

        verifyNoInteractions(apiKeyRepository);
    }

    @Test
    void shouldRejectNullApiKey() {

        Optional<ApiKey> result =
                apiKeyService.authenticate(null);

        assertTrue(result.isEmpty());

        verifyNoInteractions(apiKeyRepository);
    }

    @Test
    void shouldRevokeApiKey() {

        Long apiKeyId = 10L;

        ApiKey apiKey = new ApiKey();

        when(apiKeyRepository.findById(apiKeyId))
                .thenReturn(Optional.of(apiKey));

        apiKeyService.revoke(apiKeyId);

        assertNotNull(apiKey.getRevokedAt());

        verify(apiKeyRepository)
                .findById(apiKeyId);

        verify(apiKeyRepository)
                .save(apiKey);
    }

    @Test
    void shouldNotSaveAlreadyRevokedApiKey() {

        Long apiKeyId = 10L;

        ApiKey apiKey = new ApiKey();

        LocalDateTime revokedAt =
                LocalDateTime.now().minusMinutes(10);

        apiKey.setRevokedAt(revokedAt);

        when(apiKeyRepository.findById(apiKeyId))
                .thenReturn(Optional.of(apiKey));

        apiKeyService.revoke(apiKeyId);

        assertEquals(
                revokedAt,
                apiKey.getRevokedAt()
        );

        verify(apiKeyRepository)
                .findById(apiKeyId);

        verify(apiKeyRepository, never())
                .save(any(ApiKey.class));
    }

    @Test
    void shouldRejectUnknownApiKeyDuringRevoke() {

        Long apiKeyId = 999L;

        when(apiKeyRepository.findById(apiKeyId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> apiKeyService.revoke(apiKeyId)
                );

        assertEquals(
                "API key not found: 999",
                exception.getMessage()
        );

        verify(apiKeyRepository)
                .findById(apiKeyId);

        verify(apiKeyRepository, never())
                .save(any(ApiKey.class));
    }
}