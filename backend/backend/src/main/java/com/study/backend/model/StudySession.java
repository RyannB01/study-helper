package com.study.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Persisted study session — one row per generated event.
 * Stores all enriched data so it can be retrieved later.
 */
@Entity
@Table(name = "study_sessions")
public class StudySession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String displayTitle;
    private String date;
    private String time;
    private int difficulty;
    private int priority;

    private String videoUrl;
    private String articleUrl;

    @Column(columnDefinition = "TEXT")
    private String summary;

    // Stored as JSON string
    @Column(columnDefinition = "TEXT")
    private String flashcardsJson;

    private boolean syncedToCalendar = false;
    private String calendarEventId;

    private LocalDateTime createdAt = LocalDateTime.now();

    // --- Getters / Setters ---

    public Long getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDisplayTitle() { return displayTitle; }
    public void setDisplayTitle(String displayTitle) { this.displayTitle = displayTitle; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public int getDifficulty() { return difficulty; }
    public void setDifficulty(int difficulty) { this.difficulty = difficulty; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    public String getArticleUrl() { return articleUrl; }
    public void setArticleUrl(String articleUrl) { this.articleUrl = articleUrl; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getFlashcardsJson() { return flashcardsJson; }
    public void setFlashcardsJson(String flashcardsJson) { this.flashcardsJson = flashcardsJson; }

    public boolean isSyncedToCalendar() { return syncedToCalendar; }
    public void setSyncedToCalendar(boolean syncedToCalendar) { this.syncedToCalendar = syncedToCalendar; }

    public String getCalendarEventId() { return calendarEventId; }
    public void setCalendarEventId(String calendarEventId) { this.calendarEventId = calendarEventId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
