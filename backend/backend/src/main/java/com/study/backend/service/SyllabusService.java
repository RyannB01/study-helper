package com.study.backend.service;

import com.study.backend.model.EventRequest;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SyllabusService {

    private final TopicEnrichmentService enrichment;
    private final YouTubeService youTubeService;
    private final ArticleService articleService;
    private final AIService aiService;

    public SyllabusService(
            TopicEnrichmentService enrichment,
            YouTubeService youTubeService,
            ArticleService articleService,
            AIService aiService) {
        this.enrichment = enrichment;
        this.youTubeService = youTubeService;
        this.articleService = articleService;
        this.aiService = aiService;
    }

    // -----------------------------------------------------------------------
    // Topic extraction from raw syllabus text
    // -----------------------------------------------------------------------

    public List<String> extractTopics(String text) {
        List<String> raw = new ArrayList<>();
        for (String line : text.split("\n")) {
            raw.add(line.trim());
        }
        return enrichment.cleanTopics(raw);
    }

    // -----------------------------------------------------------------------
    // Plan generation
    // -----------------------------------------------------------------------

    /**
     * Generates a study plan from topics + interests mapped onto free slots.
     *
     * Scheduling rules:
     * - Hard topics (difficulty 3) are scheduled first / in earlier slots
     * - Max 4 sessions per day to prevent overload
     * - Hard topics get 2 consecutive slots when available
     * - Interests fill remaining slots after syllabus topics are exhausted
     * - Each event is enriched with video, article, summary, and flashcards
     */
    public List<EventRequest> generatePlan(
            List<String> topics,
            List<String> interests,
            List<String> freeSlots) {

        List<EventRequest> result = new ArrayList<>();

        if (freeSlots == null || freeSlots.isEmpty()) return result;

        // Build and prioritize topic pool (hard topics first)
        List<String> pool = buildPrioritizedPool(topics, interests);
        if (pool.isEmpty()) return result;

        // Track sessions per day (max 4 to avoid overload)
        Map<String, Integer> dailyCount = new LinkedHashMap<>();

        // Track how many slots a hard topic has consumed (for double-slot logic)
        String pendingHardTopic = null;

        int topicIndex = 0;

        for (String slot : freeSlots) {
            String[] parts = slot.trim().split(" ");
            if (parts.length < 3) continue;

            String date = parts[0];
            String time = parts[1] + " " + parts[2];

            dailyCount.putIfAbsent(date, 0);
            if (dailyCount.get(date) >= 4) continue; // daily cap

            String topic;

            // If a hard topic needs a second slot, reuse it
            if (pendingHardTopic != null) {
                topic = pendingHardTopic;
                pendingHardTopic = null;
            } else {
                topic = pool.get(topicIndex % pool.size());
                topicIndex++;

                // Hard topics get a follow-up slot for deeper study
                int difficulty = enrichment.scoreDifficulty(topic);
                if (difficulty == 3 && dailyCount.get(date) < 3) {
                    pendingHardTopic = topic;
                }
            }

            EventRequest event = buildEvent(topic, date, time, topicIndex);
            result.add(event);

            dailyCount.put(date, dailyCount.get(date) + 1);
        }

        return result;
    }

    // -----------------------------------------------------------------------
    // Internal helpers
    // -----------------------------------------------------------------------

    private List<String> buildPrioritizedPool(List<String> topics, List<String> interests) {
        List<String> cleaned = new ArrayList<>();

        if (topics != null && !topics.isEmpty()) {
            cleaned.addAll(enrichment.cleanTopics(topics));
        }

        // Prioritize: hard topics first
        List<String> prioritized = enrichment.prioritize(cleaned);

        // Append interests at the end (lower priority)
        if (interests != null) {
            for (String interest : interests) {
                String trimmed = interest.trim();
                if (!trimmed.isBlank() && !prioritized.contains(trimmed)) {
                    prioritized.add(trimmed);
                }
            }
        }

        return prioritized;
    }

    private EventRequest buildEvent(String topic, String date, String time, int index) {
        EventRequest event = new EventRequest();
        event.setTitle(topic);
        event.setDisplayTitle(enrichment.extractCoreConcept(topic));
        event.setDate(date);
        event.setTime(time);

        int difficulty = enrichment.scoreDifficulty(topic);
        event.setDifficulty(difficulty);
        event.setPriority(4 - difficulty);

        // Single Gemini call for both summary + flashcards
        AIService.TopicAIContent aiContent = aiService.generateContent(topic);

        event.setVideoUrl(youTubeService.getBestVideo(event.getDisplayTitle()));
        event.setArticleUrl(articleService.getBestArticle(topic));
        event.setSummary(aiContent.summary());
        event.setFlashcards(aiContent.flashcards());

        return event;
    }
}
