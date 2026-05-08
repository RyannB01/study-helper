package com.study.backend.model;

import java.util.List;

public class PlanRequest {

    private List<String> topics;
    private List<String> interests;
    private List<String> freeSlots;

    public List<String> getTopics() { return topics; }
    public void setTopics(List<String> topics) { this.topics = topics; }

    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) { this.interests = interests; }

    public List<String> getFreeSlots() { return freeSlots; }
    public void setFreeSlots(List<String> freeSlots) { this.freeSlots = freeSlots; }
}