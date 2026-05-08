package com.study.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.study.backend.model.EventRequest.Flashcard;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Uses Cohere command-r to generate topic summaries and flashcards.
 * - Single API call per topic (summary + flashcards combined)
 * - In-memory cache so repeated topics never re-call the API
 */
@Service
public class AIService {

    @Value("${cohere.api.key}")
    private String cohereApiKey;

    @Value("${cohere.api.url}")
    private String cohereApiUrl;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final Map<String, TopicAIContent> cache = new ConcurrentHashMap<>();

    public AIService(WebClient.Builder webClientBuilder) {
        HttpClient httpClient = HttpClient.create()
            .responseTimeout(Duration.ofSeconds(20));
        this.webClient = webClientBuilder
            .clientConnector(new ReactorClientHttpConnector(httpClient))
            .build();
        this.objectMapper = new ObjectMapper();
    }

    public record TopicAIContent(String summary, List<Flashcard> flashcards) {}

    public TopicAIContent generateContent(String topic) {
        if (!isApiConfigured() || topic == null || topic.trim().length() < 3) {
            return placeholder(topic != null ? topic : "");
        }

        String cacheKey = topic.toLowerCase().trim();
        if (cache.containsKey(cacheKey)) {
            return cache.get(cacheKey);
        }

        String prompt = """
            You are an educational assistant. The following is a study topic (possibly a full sentence from a syllabus):
            "%s"

            Understand what this topic is about and respond with ONLY valid JSON in this exact format, no markdown, no extra text:
            {
              "summary": "2-3 sentence educational summary explaining what this topic is and why it matters",
              "flashcards": [
                {"question": "...", "answer": "..."},
                {"question": "...", "answer": "..."},
                {"question": "...", "answer": "..."}
              ]
            }
            """.formatted(topic);
        try {
            String raw = callCohere(prompt);
            TopicAIContent result = parseTopicContent(raw, topic);
            cache.put(cacheKey, result);
            return result;
        } catch (Exception e) {
            System.err.println("Cohere error for '" + topic + "': " + e.getMessage());
            if (e instanceof org.springframework.web.reactive.function.client.WebClientResponseException wcre) {
                System.err.println("Cohere response body: " + wcre.getResponseBodyAsString());
            }
            return placeholder(topic);
        }
    }

    // -----------------------------------------------------------------------
    // Internal helpers
    // -----------------------------------------------------------------------

    private String callCohere(String prompt) throws Exception {
        // Cohere v2 Chat API
        Map<String, Object> requestBody = Map.of(
            "model", "command-a-03-2025",
            "messages", List.of(
                Map.of("role", "user", "content", prompt)
            )
        );

        String response = webClient.post()
            .uri(cohereApiUrl)
            .header("Authorization", "Bearer " + cohereApiKey)
            .header("Content-Type", "application/json")
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(String.class)
            .block();

        return extractCohereText(response);
    }

    private String extractCohereText(String json) throws Exception {
        JsonNode root = objectMapper.readTree(json);
        // v2 chat response: message.content[0].text
        return root.path("message").path("content").get(0).path("text").asText("");
    }

    private TopicAIContent parseTopicContent(String raw, String topic) {
        try {
            String cleaned = raw
                .replaceAll("```json", "")
                .replaceAll("```", "")
                .trim();

            JsonNode root = objectMapper.readTree(cleaned);
            String summary = root.path("summary").asText(null);
            if (summary == null || summary.isBlank()) summary = buildPlaceholderSummary(topic);

            List<Flashcard> cards = new ArrayList<>();
            for (JsonNode node : root.path("flashcards")) {
                String q = node.path("question").asText("");
                String a = node.path("answer").asText("");
                if (!q.isBlank() && !a.isBlank()) {
                    cards.add(new Flashcard(q, a));
                }
            }

            if (cards.isEmpty()) cards = buildPlaceholderFlashcards(topic);
            return new TopicAIContent(summary, cards);
        } catch (Exception e) {
            return placeholder(topic);
        }
    }

    private TopicAIContent placeholder(String topic) {
        return new TopicAIContent(buildPlaceholderSummary(topic), buildPlaceholderFlashcards(topic));
    }

    private boolean isApiConfigured() {
        return cohereApiKey != null &&
               !cohereApiKey.isBlank() &&
               !cohereApiKey.equals("YOUR_COHERE_API_KEY_HERE");
    }

    private String buildPlaceholderSummary(String topic) {
        return topic + " is an important subject in computer science and academics. " +
               "Studying it will help you understand core concepts and solve related problems.";
    }

    private List<Flashcard> buildPlaceholderFlashcards(String topic) {
        return List.of(
            new Flashcard("What is " + topic + "?", "A fundamental concept in computer science."),
            new Flashcard("Why is " + topic + " important?", "It forms the basis for many real-world applications."),
            new Flashcard("What is a key technique in " + topic + "?", "There are several core approaches to master.")
        );
    }
}
