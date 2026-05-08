package com.study.backend.controller;

import com.study.backend.model.EventRequest;
import com.study.backend.service.GoogleCalendarService;
import com.study.backend.service.StudySessionService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SyncController {

    private final GoogleCalendarService calendarService;
    private final StudySessionService sessionService;

    public SyncController(GoogleCalendarService calendarService,
                          StudySessionService sessionService) {
        this.calendarService = calendarService;
        this.sessionService = sessionService;
    }

    @PostMapping("/sync")
    public ResponseEntity<?> syncEvents(
            @RequestBody List<EventRequest> events,
            @RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient client
    ) {
        if (client == null) {
            return ResponseEntity.status(401).body("Not logged in with Google");
        }

        int synced = 0;
        int failed = 0;

        for (EventRequest e : events) {
            try {
                String calendarEventId = calendarService.createEvent(
                    client,
                    e.getTitle(),
                    e.getDisplayTitle(),
                    e.getDate(),
                    e.getTime(),
                    e.getSummary(),
                    e.getVideoUrl(),
                    e.getArticleUrl()
                );

                // Mark as synced in DB if we have a session ID
                if (e.getId() != null) {
                    sessionService.markSynced(e.getId(), calendarEventId);
                }

                synced++;
            } catch (Exception ex) {
                System.err.println("Failed to sync event '" + e.getTitle() + "': " + ex.getMessage());
                failed++;
            }
        }

        String msg = synced + " event(s) synced to Google Calendar";
        if (failed > 0) msg += ", " + failed + " failed";
        return ResponseEntity.ok(msg);
    }
}
