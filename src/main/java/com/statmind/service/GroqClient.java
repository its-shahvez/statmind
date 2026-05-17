package com.statmind.service;

import java.util.List;

import com.statmind.exception.GroqApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

@Service
public class GroqClient {

    private final RestTemplate restTemplate;
    private final String apiKey;
    private final String apiUrl;
    private final String model;
    private final double temperature;

    public GroqClient(
            RestTemplate restTemplate,
            @Value("${groq.api.key}") String apiKey,
            @Value("${groq.api.url}") String apiUrl,
            @Value("${groq.api.model}") String model,
            @Value("${groq.api.temperature}") double temperature
    ) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.model = model;
        this.temperature = temperature;
    }

    public String analyze(String csvData, String question) {
        if (!StringUtils.hasText(apiKey)) {
            throw new GroqApiException("GROQ_API_KEY is not configured");
        }

        GroqChatRequest request = new GroqChatRequest(
                model,
                List.of(
                        new GroqMessage(
                                "system",
                                """
                                You are StatMind, a precise statistics analyst.
                                Analyze CSV data carefully, answer the user's exact question, and explain statistical reasoning in clean text.
                                Include useful summaries, calculations, assumptions, caveats, and suggested next steps when relevant.
                                Do not invent columns or values that are not present in the CSV.
                                """
                        ),
                        new GroqMessage(
                                "user",
                                "Question:\n" + question + "\n\nCSV data:\n" + csvData
                        )
                ),
                temperature
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        try {
            GroqChatResponse response = restTemplate.postForObject(
                    apiUrl,
                    new HttpEntity<>(request, headers),
                    GroqChatResponse.class
            );
            return extractContent(response);
        } catch (RestClientResponseException exception) {
            throw new GroqApiException(
                    "Groq API request failed with status " + exception.getStatusCode().value(),
                    exception
            );
        } catch (RestClientException exception) {
            throw new GroqApiException("Groq API request failed", exception);
        }
    }

    private String extractContent(GroqChatResponse response) {
        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            throw new GroqApiException("Groq API returned an empty response");
        }

        GroqChoice choice = response.choices().getFirst();
        if (choice.message() == null || !StringUtils.hasText(choice.message().content())) {
            throw new GroqApiException("Groq API returned no analysis content");
        }

        return choice.message().content().trim();
    }

    public record GroqChatRequest(
            String model,
            List<GroqMessage> messages,
            double temperature
    ) {
    }

    public record GroqChatResponse(List<GroqChoice> choices) {
    }

    public record GroqChoice(GroqMessage message) {
    }

    public record GroqMessage(String role, String content) {
    }
}
