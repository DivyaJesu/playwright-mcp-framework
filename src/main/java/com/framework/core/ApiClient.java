package com.framework.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ApiClient {
    private final ConfigManager config;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ApiClient() {
        config = ConfigManager.getInstance();
        httpClient = HttpClient.newHttpClient();
        objectMapper = new ObjectMapper();
    }

    public JsonNode getUsers() {
        String url = config.getApiBaseUrl() + config.getApiUsersEndpoint();
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET();

        String authToken = config.getApiAuthToken();
        if (authToken != null && !authToken.isBlank()) {
            requestBuilder.header("Authorization", authToken);
        }

        HttpRequest request = requestBuilder.build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new RuntimeException("API returned HTTP " + response.statusCode());
            }
            return objectMapper.readTree(response.body());
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Failed to execute API request", e);
        }
    }
}
