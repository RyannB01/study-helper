package com.study.backend.service;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;

import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Locale;

@Service
public class GoogleCalendarService {

    // Handles both "9:00 AM" and "09:00 AM"
    private static final DateTimeFormatter INPUT_FORMATTER = new DateTimeFormatterBuilder()
        .parseCaseInsensitive()
        .appendPattern("yyyy-MM-dd ")
        .appendPattern("[h:mm a][hh:mm a]")
        .toFormatter(Locale.ENGLISH);

    private static final DateTimeFormatter ISO_FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * Creates a Google Calendar event with full study session details.
     * Returns the created event ID.
     */
    public String createEvent(
            OAuth2AuthorizedClient client,
            String title,
            String displayTitle,
            String date,
            String time,
            String summary,
            String videoUrl,
            String articleUrl
    ) throws Exception {

        String accessToken = client.getAccessToken().getTokenValue();

        Calendar service = new Calendar.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                request -> request.getHeaders().setAuthorization("Bearer " + accessToken)
        ).setApplicationName("Study Planner").build();

        LocalDateTime startDateTime = LocalDateTime.parse(date + " " + time, INPUT_FORMATTER);
        LocalDateTime endDateTime = startDateTime.plusHours(1);

        String isoStart = startDateTime.format(ISO_FORMATTER);
        String isoEnd = endDateTime.format(ISO_FORMATTER);

        // Use displayTitle for calendar event name, fall back to title
        String eventTitle = (displayTitle != null && !displayTitle.isBlank()) ? displayTitle : title;

        // Build rich description
        StringBuilder description = new StringBuilder();
        if (summary != null && !summary.isBlank()) {
            description.append(summary).append("\n\n");
        }
        if (videoUrl != null && !videoUrl.isBlank()) {
            description.append("▶ Video: ").append(videoUrl).append("\n");
        }
        if (articleUrl != null && !articleUrl.isBlank()) {
            description.append("📖 Article: ").append(articleUrl).append("\n");
        }

        Event event = new Event()
            .setSummary("📚 " + eventTitle)
            .setDescription(description.toString().trim());

        EventDateTime start = new EventDateTime()
            .setDateTime(new com.google.api.client.util.DateTime(isoStart))
            .setTimeZone("Asia/Kolkata");

        EventDateTime end = new EventDateTime()
            .setDateTime(new com.google.api.client.util.DateTime(isoEnd))
            .setTimeZone("Asia/Kolkata");

        event.setStart(start);
        event.setEnd(end);

        Event created = service.events().insert("primary", event).execute();
        System.out.println("Calendar event created: " + created.getSummary() + " | ID: " + created.getId());
        return created.getId();
    }
}
