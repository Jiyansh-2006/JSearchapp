package com.jsearch.search.controller;

import com.jsearch.search.dto.CreateApiKeyRequest;
import com.jsearch.search.dto.CreateApiKeyResponse;
import com.jsearch.search.service.ApiKeyService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/auth/api-keys")
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    public ApiKeyController(
            ApiKeyService apiKeyService
    ) {
        this.apiKeyService = apiKeyService;
    }

    /**
     * Creates an API key for an existing user.
     *
     * This endpoint requires an already authenticated API key
     * through the X-API-Key header.
     */
    @PostMapping
    public ResponseEntity<CreateApiKeyResponse> createApiKey(
            @Valid @RequestBody CreateApiKeyRequest request
    ) {

        String rawKey =
                apiKeyService.createApiKey(
                        request.getUserId(),
                        request.getRateLimit()
                );

        return ResponseEntity.ok(
                new CreateApiKeyResponse(
                        rawKey,
                        "API key created successfully. Store it securely; it will not be shown again."
                )
        );
    }

    /**
     * TEMPORARY BOOTSTRAP ENDPOINT
     *
     * Creates the first API key for the Docker bootstrap user.
     *
     * User ID 1 is the docker-user created manually in the
     * Docker MySQL database.
     *
     * IMPORTANT:
     * Remove this endpoint after the first API key has been created.
     */

    /**
     * Revokes an API key.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> revokeApiKey(
            @PathVariable Long id
    ) {

        apiKeyService.revoke(id);

        return ResponseEntity.noContent().build();
    }
}