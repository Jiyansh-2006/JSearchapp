package com.jsearch.search.service;

import com.jsearch.search.entity.ApiKey;
import com.jsearch.search.entity.User;
import com.jsearch.search.repository.ApiKeyRepository;
import com.jsearch.search.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

@Service
public class ApiKeyService {

    private static final String KEY_PREFIX = "jsk_";
    private static final String SERVICE_USERNAME = "jsearch-service";

    private final ApiKeyRepository apiKeyRepository;
    private final UserRepository userRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public ApiKeyService(
            ApiKeyRepository apiKeyRepository,
            UserRepository userRepository
    ) {
        this.apiKeyRepository = apiKeyRepository;
        this.userRepository = userRepository;
    }

    /**
     * Generates a secure random API key.
     */
    public String generateRawKey() {

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        return KEY_PREFIX
                + Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    /**
     * Creates SHA-256 hash of the raw API key.
     */
    public String hashKey(String rawKey) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash =
                    digest.digest(
                            rawKey.getBytes(StandardCharsets.UTF_8)
                    );

            StringBuilder result = new StringBuilder();

            for (byte b : hash) {
                result.append(String.format("%02x", b));
            }

            return result.toString();

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to hash API key",
                    e
            );
        }
    }

    /**
     * Creates and stores a new API key for a user.
     *
     * The raw API key is returned only once.
     * Only the SHA-256 hash is stored in MySQL.
     */
    @Transactional
    public String createApiKey(
            Long userId,
            Integer rateLimit
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "User not found: " + userId
                                )
                        );

        String rawKey = generateRawKey();

        String keyHash = hashKey(rawKey);

        ApiKey apiKey = new ApiKey();

        apiKey.setKeyHash(keyHash);
        apiKey.setUser(user);

        apiKey.setRateLimit(
                rateLimit != null
                        ? rateLimit
                        : 100
        );

        apiKey.setCreatedAt(
                LocalDateTime.now()
        );

        apiKeyRepository.save(apiKey);

        return rawKey;
    }

    @Transactional
    public void ensureServiceApiKey(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) {
            throw new IllegalArgumentException(
                    "The service API key must be configured."
            );
        }

        String keyHash = hashKey(rawKey);
        Optional<ApiKey> existingKey =
                apiKeyRepository.findByKeyHash(keyHash);

        if (existingKey.isPresent()) {
            ApiKey apiKey = existingKey.get();
            if (apiKey.getRevokedAt() != null) {
                throw new IllegalStateException(
                        "The configured service API key is revoked. "
                                + "Rotate JSEARCH_API_KEY before restarting."
                );
            }
            return;
        }

        User user = userRepository.findByUsername(SERVICE_USERNAME)
                .orElseGet(() -> {
                    User serviceUser = new User();
                    serviceUser.setUsername(SERVICE_USERNAME);
                    serviceUser.setPasswordHash("!");
                    serviceUser.setRole("USER");
                    serviceUser.setCreatedAt(LocalDateTime.now());
                    return userRepository.save(serviceUser);
                });

        ApiKey apiKey = new ApiKey();
        apiKey.setKeyHash(keyHash);
        apiKey.setUser(user);
        apiKey.setRateLimit(100);
        apiKey.setCreatedAt(LocalDateTime.now());
        apiKeyRepository.save(apiKey);
    }

    /**
     * Authenticates an API key.
     */
    @Transactional(readOnly = true)
    public Optional<ApiKey> authenticate(
            String rawKey
    ) {

        if (rawKey == null || rawKey.isBlank()) {
            return Optional.empty();
        }

        String keyHash = hashKey(rawKey);

        Optional<ApiKey> anyKey =
                apiKeyRepository.findByKeyHash(keyHash);

        System.out.println(
                "AUTH DEBUG -> Exact hash found: " + anyKey.isPresent()
        );

        if (anyKey.isPresent()) {
            System.out.println(
                    "AUTH DEBUG -> Revoked at: "
                            + anyKey.get().getRevokedAt()
            );
        }

        System.out.println("AUTH DEBUG -> Header received: true");
        System.out.println("AUTH DEBUG -> Key length: " + rawKey.length());
        System.out.println("AUTH DEBUG -> Prefix valid: " + rawKey.startsWith("jsk_"));
        System.out.println("AUTH DEBUG -> Hash prefix: " + keyHash.substring(0, 8));

        Optional<ApiKey> result =
                apiKeyRepository
                        .findByKeyHashAndRevokedAtIsNull(
                                keyHash
                        );

        if (result.isEmpty()) {
            return Optional.empty();
        }

        ApiKey apiKey = result.get();

        /*
         * Force initialization of the lazy User proxy
         * while the transaction is active.
         */
        apiKey.getUser().getUsername();

        return Optional.of(apiKey);
    }

    /**
     * Revokes an API key.
     */
    @Transactional
    public void revoke(
            Long apiKeyId
    ) {

        ApiKey apiKey =
                apiKeyRepository.findById(apiKeyId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "API key not found: "
                                                + apiKeyId
                                )
                        );

        if (apiKey.getRevokedAt() == null) {

            apiKey.setRevokedAt(
                    LocalDateTime.now()
            );

            apiKeyRepository.save(apiKey);
        }
    }
}