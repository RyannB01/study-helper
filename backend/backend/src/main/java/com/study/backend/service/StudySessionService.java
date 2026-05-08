package com.study.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.study.backend.model.EventRequest;
import com.study.backend.model.StudySession;
import com.study.backend.repository.StudySessionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudySessionService {

    private final StudySessionRepository repository;
    private final ObjectMapper objectMapper;

    public StudySessionService(StudySessionRepository repository) {
        this.repository = repository;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Persist a list of generated events to the database.
     */
    public void saveAll(List<EventRequest> events) {
        for (EventRequest e : events) {
            StudySession session = new StudySession();
            session.setTitle(e.getTitle());
            session.setDisplayTitle(e.getDisplayTitle());
            session.setDate(e.getDate());
            session.setTime(e.getTime());
            session.setDifficulty(e.getDifficulty());
            session.setPriority(e.getPriority());
            session.setVideoUrl(e.getVideoUrl());
            session.setArticleUrl(e.getArticleUrl());
            session.setSummary(e.getSummary());

            try {
                session.setFlashcardsJson(objectMapper.writeValueAsString(e.getFlashcards()));
            } catch (Exception ex) {
                session.setFlashcardsJson("[]");
            }

            StudySession saved = repository.save(session);
            e.setId(saved.getId()); // write DB id back so sync can reference it
        }
    }

    /**
     * Mark a session as synced to Google Calendar and store the event ID.
     */
    public void markSynced(Long sessionId, String calendarEventId) {
        repository.findById(sessionId).ifPresent(session -> {
            session.setSyncedToCalendar(true);
            session.setCalendarEventId(calendarEventId);
            repository.save(session);
        });
    }

    public List<StudySession> getAll() {
        return repository.findAll();
    }

    public List<StudySession> getByDate(String date) {
        return repository.findByDateOrderByTimeAsc(date);
    }
}
