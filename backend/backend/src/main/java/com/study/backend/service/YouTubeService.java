package com.study.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

/**
 * Fetches the best educational YouTube video for a given topic
 * using the YouTube Data API v3.
 */
@Service
public class YouTubeService {

    private static final String YOUTUBE_SEARCH_URL =
        "https://www.googleapis.com/youtube/v3/search";

    @Value("${youtube.api.key}")
    private String apiKey;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public YouTubeService(WebClient.Builder webClientBuilder) {
        HttpClient httpClient = HttpClient.create()
            .responseTimeout(Duration.ofSeconds(10));
        this.webClient = webClientBuilder
            .clientConnector(new ReactorClientHttpConnector(httpClient))
            .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Returns the URL of the top educational YouTube video for the topic.
     * Falls back to a search URL if the API key is not configured or call fails.
     */
    public String getBestVideo(String topic) {
        if (apiKey == null || apiKey.isBlank() || apiKey.equals("YOUR_YOUTUBE_API_KEY_HERE")) {
            return buildFallbackUrl(topic);
        }

        try {
            String response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                    .scheme("https")
                    .host("www.googleapis.com")
                    .path("/youtube/v3/search")
                    .queryParam("part", "snippet")
                    .queryParam("q", topic + " tutorial")
                    .queryParam("type", "video")
                    .queryParam("videoCategoryId", "27") // Education category
                    .queryParam("order", "relevance")
                    .queryParam("maxResults", "5")
                    .queryParam("key", apiKey)
                    .build())
                .retrieve()
                .bodyToMono(String.class)
                .block();

            return extractBestVideoUrl(response, topic);

        } catch (Exception e) {
            System.err.println("YouTube API error for topic '" + topic + "': " + e.getMessage());
            return buildFallbackUrl(topic);
        }
    }

    /**
     * Picks the best video from the search results.
     * Prefers videos from known educational channels if present.
     */
    private String extractBestVideoUrl(String json, String topic) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode items = root.path("items");

            if (items.isEmpty()) return buildFallbackUrl(topic);

            // Preferred educational channel names (partial match)
            String[] preferredChannels = {
                "freeCodeCamp", "MIT OpenCourseWare", "Khan Academy",
                "Traversy Media", "Fireship", "TechWith Tim", "CS Dojo",
                "Abdul Bari", "Jenny's Lectures", "Neso Academy",
                "Gate Smashers", "CodeWithHarry", "Apna College"
            };

            String bestVideoId = null;

            // First pass: look for preferred channels
            for (JsonNode item : items) {
                String channelTitle = item.path("snippet").path("channelTitle").asText("");
                for (String preferred : preferredChannels) {
                    if (channelTitle.toLowerCase().contains(preferred.toLowerCase())) {
                        bestVideoId = item.path("id").path("videoId").asText(null);
                        break;
                    }
                }
                if (bestVideoId != null) break;
            }

            // Second pass: just take the first result
            if (bestVideoId == null) {
                bestVideoId = items.get(0).path("id").path("videoId").asText(null);
            }

            if (bestVideoId != null && !bestVideoId.isBlank()) {
                return "https://www.youtube.com/watch?v=" + bestVideoId;
            }

        } catch (Exception e) {
            System.err.println("Failed to parse YouTube response: " + e.getMessage());
        }

        return buildFallbackUrl(topic);
    }

    private String buildFallbackUrl(String topic) {
        return "https://www.youtube.com/results?search_query=" +
               topic.replace(" ", "+") + "+tutorial";
    }
}
