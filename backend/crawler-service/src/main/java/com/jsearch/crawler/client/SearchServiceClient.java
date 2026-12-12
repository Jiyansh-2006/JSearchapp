package com.jsearch.crawler.client;

import com.jsearch.crawler.model.CrawledPage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SearchServiceClient {

    private final RestClient restClient;
    private final String apiKey;

    public SearchServiceClient(
            @Value("${search-service.base-url:http://localhost:8081/api}") String baseUrl,
            @Value("${search-service.api-key:}") String apiKey) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        this.apiKey = apiKey != null ? apiKey : "";

        System.out.println("Search Service URL: " + baseUrl);
        System.out.println("Search Service API key configured: " + !this.apiKey.isBlank());
    }

    public void indexPage(CrawledPage page) {

        if (page == null || page.getContent() == null || page.getContent().isBlank()) {
            return;
        }

        System.out.println(
                "Sending page to Search Service: " + page.getUrl()
        );

        try {

            restClient.post()
                    .uri("/v1/documents")
                    .header("X-API-Key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new DocumentRequest(
                            page.getUrl(),
                            page.getTitle(),
                            page.getContent()
                    ))
                    .retrieve()
                    .toBodilessEntity();

            System.out.println(
                    "Successfully indexed: " + page.getUrl()
            );

        } catch (Exception e) {

            System.err.println("FAILED TO INDEX PAGE");
            System.err.println("URL: " + page.getUrl());
            System.err.println("Exception: " + e.getClass().getName());
            System.err.println("Message: " + e.getMessage());

            throw e;
        }
    }

    private record DocumentRequest(
            String url,
            String title,
            String content
    ) {
    }
}
