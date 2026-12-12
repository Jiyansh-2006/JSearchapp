package com.jsearch.search.dto;

public class CreateApiKeyResponse {

    private String apiKey;
    private String message;

    public CreateApiKeyResponse() {
    }

    public CreateApiKeyResponse(
            String apiKey,
            String message
    ) {
        this.apiKey = apiKey;
        this.message = message;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}