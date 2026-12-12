package com.jsearch.search.config;

import com.jsearch.search.service.ApiKeyService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("render")
public class ApiKeyBootstrapRunner implements ApplicationRunner {

    private final ApiKeyService apiKeyService;
    private final String apiKey;

    public ApiKeyBootstrapRunner(
            ApiKeyService apiKeyService,
            @Value("${JSEARCH_API_KEY:}") String apiKey
    ) {
        this.apiKeyService = apiKeyService;
        this.apiKey = apiKey;
    }

    @Override
    public void run(ApplicationArguments args) {
        apiKeyService.ensureServiceApiKey(apiKey);
    }
}
