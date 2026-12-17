
package com.agron.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

@Service
public class GroqService {

    private final RestClient restClient;

    @Value("${groq.api-key:}")
    private String apiKey;

    @Value("${groq.model:openai/gpt-oss-120b}")
    private String model;

    public GroqService(
            RestClient.Builder restClientBuilder,
            @Value("${groq.api-url:https://api.groq.com/openai/v1/chat/completions}")
            String apiUrl) {

        this.restClient = restClientBuilder
                .baseUrl(apiUrl)
                .build();
    }

    /**
     * Generate an AI response using Groq.
     */
    public String generateResponse(String prompt) {

        return generateResponse(
                "You are AGRON AI, a helpful agricultural assistant. "
                + "Give accurate, simple and practical answers to farmers.",
                prompt
        );
    }

    /**
     * Generate an AI response with a custom system instruction.
     */
    public String generateResponse(String systemPrompt, String userPrompt) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Groq API key is missing. Configure GROQ_API_KEY."
            );
        }

        if (userPrompt == null || userPrompt.isBlank()) {
            throw new IllegalArgumentException(
                    "User prompt cannot be empty."
            );
        }

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of(
                                "role", "system",
                                "content", systemPrompt
                        ),
                        Map.of(
                                "role", "user",
                                "content", userPrompt
                        )
                ),
                "temperature", 0.5,
                "max_completion_tokens", 2048
        );

        try {

            JsonNode response = restClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + apiKey
                    )
                    .body(requestBody)
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null
                    || !response.has("choices")
                    || response.path("choices").isEmpty()) {

                throw new IllegalStateException(
                        "Groq returned an empty response."
                );
            }

            String content = response
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText("");

            if (content.isBlank()) {
                throw new IllegalStateException(
                        "Groq generated an empty response."
                );
            }

            return content.trim();

        } catch (RestClientException e) {

            throw new RuntimeException(
                    "Failed to communicate with Groq API: "
                            + e.getMessage(),
                    e
            );
        }
    }
}
