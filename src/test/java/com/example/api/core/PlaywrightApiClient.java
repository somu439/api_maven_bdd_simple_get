package com.example.api.core;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;

import java.util.HashMap;
import java.util.Map;

public class PlaywrightApiClient implements AutoCloseable {
    private final Playwright playwright;
    private final APIRequestContext requestContext;

    public PlaywrightApiClient(String baseUrl, Map<String, String> headers) {
        this.playwright = Playwright.create();
        Map<String, String> normalizedHeaders = headers == null ? new HashMap<>() : new HashMap<>(headers);
        this.requestContext = playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL(baseUrl)
                .setExtraHTTPHeaders(normalizedHeaders));
    }

    public APIResponse get(String path) {
        return requestContext.get(path);
    }

    public APIResponse get(String path, Map<String, String> headers) {
        RequestOptions options = RequestOptions.create();
        if (headers != null) {
            headers.forEach(options::setHeader);
        }
        return requestContext.get(path, options);
    }

    @Override
    public void close() {
        if (requestContext != null) {
            requestContext.dispose();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}
