package com.example.api.core;

import com.microsoft.playwright.APIResponse;

import java.util.HashMap;
import java.util.Map;

public class TestContext {
    private PlaywrightApiClient apiClient;
    private APIResponse lastResponse;
    private String baseUrl;
    private Map<String, String> headers = new HashMap<>();

    public void initialize(String baseUrl, Map<String, String> headers) {
        this.baseUrl = baseUrl;
        this.headers = headers == null ? new HashMap<>() : new HashMap<>(headers);
        this.apiClient = new PlaywrightApiClient(this.baseUrl, this.headers);
    }

    public PlaywrightApiClient getApiClient() {
        return apiClient;
    }

    public void setLastResponse(APIResponse lastResponse) {
        this.lastResponse = lastResponse;
    }

    public APIResponse getLastResponse() {
        return lastResponse;
    }

    public void close() {
        if (apiClient != null) {
            apiClient.close();
            apiClient = null;
        }
        lastResponse = null;
    }
}
