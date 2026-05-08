package com.study.backend.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class StudyPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ElementCollection
    private List<String> topics;

    @ElementCollection
    private List<String> interests;

    @ElementCollection
    private List<String> freeSlots;

    @ElementCollection
    private List<String> generatedEvents;

    public Long getId() { return id; }

    public List<String> getTopics() { return topics; }
    public void setTopics(List<String> topics) { this.topics = topics; }

    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) { this.interests = interests; }

    public List<String> getFreeSlots() { return freeSlots; }
    public void setFreeSlots(List<String> freeSlots) { this.freeSlots = freeSlots; }

    public List<String> getGeneratedEvents() { return generatedEvents; }
    public void setGeneratedEvents(List<String> generatedEvents) { this.generatedEvents = generatedEvents; }
}