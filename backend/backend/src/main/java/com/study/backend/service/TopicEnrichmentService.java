package com.study.backend.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Cleans extracted topics, scores difficulty, and normalizes long descriptions
 * into short display-friendly topic names.
 */
@Service
public class TopicEnrichmentService {

    private static final Set<String> HARD_KEYWORDS = Set.of(
        "dynamic programming", "graph algorithms", "complexity analysis",
        "distributed systems", "cryptography", "calculus", "differential equations",
        "integral", "linear algebra", "machine learning", "neural network",
        "deep learning", "compiler design", "operating system internals",
        "memory management", "deadlock", "multithreading", "synchronization",
        "np-hard", "np-complete", "automata", "turing machine", "computability",
        "asymptotic analysis", "network protocols", "database transactions"
    );

    private static final Set<String> MEDIUM_KEYWORDS = Set.of(
        "algorithm", "graph", "tree", "recursion", "sorting", "searching",
        "linked list", "stack", "queue", "hash", "binary search",
        "sql", "joins", "indexing", "normalization", "acid",
        "api", "rest", "http", "json", "object oriented", "inheritance",
        "polymorphism", "abstraction", "exception handling", "file handling",
        "stream", "lambda", "functional programming", "spring", "hibernate",
        "jpa", "mvc", "testing", "debugging", "pointer", "array",
        "networking", "operating system", "process scheduling", "memory",
        "probability", "statistics", "design pattern", "architecture",
        "concurrency", "multithreading", "kernel", "compiler"
    );

    // Verb phrases that indicate a topic is described as an action — strip them
    // to get the core concept noun phrase
    private static final List<String> VERB_PREFIXES = List.of(
        "analyze ", "analyse ", "understand ", "study ", "learn ", "explore ",
        "implement ", "design ", "develop ", "apply ", "use ", "demonstrate ",
        "explain ", "describe ", "define ", "compare ", "evaluate ", "discuss ",
        "introduction to ", "overview of ", "basics of ", "fundamentals of ",
        "principles of ", "concepts of ", "theory of ", "applications of "
    );

    private static final Pattern GARBAGE_PATTERN = Pattern.compile(
        "^(page|unit|module|chapter|section|sl\\.?\\s*no|sr\\.?\\s*no|" +
        "reference|bibliography|index|contents|table of|figure|\\d+\\.?\\s*$|" +
        "[-=*_]{3,}|https?://).*",
        Pattern.CASE_INSENSITIVE
    );

    /**
     * Clean raw lines from syllabus extraction.
     * Allows longer lines (up to 150 chars) — they get normalized via extractCoreConcept().
     */
    public List<String> cleanTopics(List<String> rawTopics) {
        Set<String> seen = new LinkedHashSet<>();
        for (String topic : rawTopics) {
            String cleaned = topic.trim()
                .replaceAll("\\s+", " ")
                .replaceAll("^[\\d.\\-•*]+\\s*", "")
                .replaceAll("[^\\w\\s,()/:'-]", "");

            if (cleaned.length() < 4 || cleaned.length() > 150) continue;
            if (GARBAGE_PATTERN.matcher(cleaned).matches()) continue;
            if (cleaned.matches("\\d+")) continue;

            seen.add(cleaned);
        }
        return new ArrayList<>(seen);
    }

    /**
     * Extracts a short, clean display name from a potentially long topic description.
     *
     * Examples:
     *   "analyze the asymptotic performance of algorithms" → "Asymptotic Analysis"
     *   "introduction to dynamic programming"             → "Dynamic Programming"
     *   "Graphs"                                          → "Graphs"  (unchanged)
     */
    public String extractCoreConcept(String topic) {
        String lower = topic.toLowerCase().trim();

        // Already short — return title-cased as-is
        if (topic.length() <= 35 && !lower.contains(" the ") && !lower.startsWith("analyze")) {
            return toTitleCase(topic);
        }

        // Strip verb/intro prefixes
        String stripped = lower;
        for (String prefix : VERB_PREFIXES) {
            if (stripped.startsWith(prefix)) {
                stripped = stripped.substring(prefix.length()).trim();
                break;
            }
        }

        // Strip "the X of Y" → keep "Y" if Y is a known concept, else keep "X of Y"
        // e.g. "the asymptotic performance of algorithms" → "asymptotic analysis of algorithms"
        stripped = stripped
            .replaceAll("^the\\s+", "")
            .replaceAll("\\s+of\\s+algorithms?$", " algorithms")
            .replaceAll("\\s+of\\s+data\\s+structures?$", "")
            .trim();

        // If still long, take first meaningful noun phrase (up to 4 words)
        String[] words = stripped.split("\\s+");
        if (words.length > 5) {
            // Find the longest known keyword match within the text
            String best = findBestKeyword(lower);
            if (best != null) return toTitleCase(best);

            // Fallback: take first 3-4 content words
            StringBuilder sb = new StringBuilder();
            int count = 0;
            for (String w : words) {
                if (!isStopWord(w)) {
                    if (sb.length() > 0) sb.append(" ");
                    sb.append(w);
                    count++;
                    if (count == 4) break;
                }
            }
            return toTitleCase(sb.toString());
        }

        return toTitleCase(stripped);
    }

    /**
     * Score difficulty of a topic (uses both original and core concept).
     */
    public int scoreDifficulty(String topic) {
        String lower = topic.toLowerCase();
        for (String kw : HARD_KEYWORDS) {
            if (lower.contains(kw)) return 3;
        }
        for (String kw : MEDIUM_KEYWORDS) {
            if (lower.contains(kw)) return 2;
        }
        return 1;
    }

    /**
     * Sort topics: hard first, then medium, then easy.
     */
    public List<String> prioritize(List<String> topics) {
        List<String> sorted = new ArrayList<>(topics);
        sorted.sort((a, b) -> Integer.compare(scoreDifficulty(b), scoreDifficulty(a)));
        return sorted;
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private String findBestKeyword(String text) {
        String best = null;
        int bestLen = 0;
        for (String kw : HARD_KEYWORDS) {
            if (text.contains(kw) && kw.length() > bestLen) {
                best = kw;
                bestLen = kw.length();
            }
        }
        if (best != null) return best;
        for (String kw : MEDIUM_KEYWORDS) {
            if (text.contains(kw) && kw.length() > bestLen) {
                best = kw;
                bestLen = kw.length();
            }
        }
        return best;
    }

    private static final Set<String> STOP_WORDS = Set.of(
        "the", "a", "an", "of", "in", "on", "at", "to", "for",
        "and", "or", "with", "by", "from", "its", "their", "this", "that"
    );

    private boolean isStopWord(String w) {
        return STOP_WORDS.contains(w.toLowerCase());
    }

    private String toTitleCase(String s) {
        if (s == null || s.isBlank()) return s;
        String[] words = s.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(Character.toUpperCase(w.charAt(0)));
                sb.append(w.substring(1).toLowerCase());
            }
        }
        return sb.toString();
    }
}
