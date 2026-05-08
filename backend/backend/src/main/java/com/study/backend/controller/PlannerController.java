package com.study.backend.controller;

import com.study.backend.model.EventRequest;
import com.study.backend.service.FileParserService;
import com.study.backend.service.StudySessionService;
import com.study.backend.service.SyllabusService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PlannerController {

    private final FileParserService fileParserService;
    private final SyllabusService syllabusService;
    private final StudySessionService sessionService;

    public PlannerController(FileParserService fileParserService,
                             SyllabusService syllabusService,
                             StudySessionService sessionService) {
        this.fileParserService = fileParserService;
        this.syllabusService = syllabusService;
        this.sessionService = sessionService;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generate(@RequestBody Map<String, Object> body) {
        try {
            @SuppressWarnings("unchecked")
            List<String> topics = (List<String>) body.get("topics");
            @SuppressWarnings("unchecked")
            List<String> interests = (List<String>) body.get("interests");
            @SuppressWarnings("unchecked")
            List<String> freeSlots = (List<String>) body.get("freeSlots");

            List<EventRequest> plan = syllabusService.generatePlan(topics, interests, freeSlots);
            sessionService.saveAll(plan); // persist to DB
            return ResponseEntity.ok(plan);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error generating plan: " + e.getMessage());
        }
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam List<String> freeSlots,
            @RequestParam(required = false) List<String> interests
    ) {
        try {
            String text = fileParserService.extractText(file);
            List<String> topics = syllabusService.extractTopics(text);
            List<EventRequest> plan = syllabusService.generatePlan(topics, interests, freeSlots);
            sessionService.saveAll(plan); // persist to DB
            return ResponseEntity.ok(plan);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error processing file: " + e.getMessage());
        }
    }

    @PostMapping("/topics/extract")
    public ResponseEntity<?> extractTopics(@RequestParam("file") MultipartFile file) {
        try {
            String text = fileParserService.extractText(file);
            List<String> topics = syllabusService.extractTopics(text);
            return ResponseEntity.ok(Map.of("topics", topics, "count", topics.size()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error extracting topics: " + e.getMessage());
        }
    }

    @GetMapping("/sessions")
    public ResponseEntity<?> getSessions() {
        return ResponseEntity.ok(sessionService.getAll());
    }

    @GetMapping("/sessions/{date}")
    public ResponseEntity<?> getSessionsByDate(@PathVariable String date) {
        return ResponseEntity.ok(sessionService.getByDate(date));
    }
}
