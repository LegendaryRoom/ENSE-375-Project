package com.ense375.simulator.model;

import java.util.Collections;
import java.util.List;

/**
 * Represents a data-driven life or territory scenario parsed from events.json.
 */
public class LifeEvent {
    private final String id;
    private final String title;
    private final String description;
    private final int minAge;
    private final int maxAge;
    private final List<EventChoice> choices;

    public LifeEvent(String id, String title, String description, int minAge, int maxAge, List<EventChoice> choices) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.choices = Collections.unmodifiableList(choices);
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getMinAge() { return minAge; }
    public int getMaxAge() { return maxAge; }
    public List<EventChoice> getChoices() { return choices; }
}
