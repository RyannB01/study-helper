package com.study.backend.controller;

import com.study.backend.model.EventRequest;
import com.study.backend.service.GoogleCalendarService;
import com.study.backend.service.StudySessionService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SyncController {

    private final GoogleCalendarService calendarService;
    private final StudySessionService sessionService;
    private final OAuth2AuthorizedClientService authorizedClientService;

    public SyncController(GoogleCalendarService calendarService,
                          StudySessionService sessionService,
                          OAuth2AuthorizedClientService authorizedClientService) {
        this.calendarService = calendarService;
        this.sessionService = sessionService;
        this.authorizedClientService = authorizedClientService;
    }

    @PostMapping("/sync")
    public ResponseEntity<?> syncEvents(
            @RequestBody List<EventRequest> events,
            @AuthenticationPrincipal OAuth2User principal
    ) {
        // Return 401 JSON (not a redirect) so frontend can handle it
        if (principal == null) {
            return ResponseEntity.status(401).body("Not logged in with Google");
        }

        String sub = principal.getAttribute("sub");
        OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient("google", sub);

        if (client == null) {
            return ResponseEntity.status(401).body("No Google token found — please log in again");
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
                if (e.getId() != null) {
                    sessionService.markSynced(e.getId(), calendarEventId);
                }
                synced++;
            } catch (Exception ex) {
                System.err.println("Failed to sync '" + e.getTitle() + "': " + ex.getMessage());
                failed++;
            }
        }

        String msg = synced + " event(s) synced to Google Calendar";
        if (failed > 0) msg += ", " + failed + " failed";
        return ResponseEntity.ok(msg);
    }
}
