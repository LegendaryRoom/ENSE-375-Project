package com.ense375.simulator.controller;

import com.ense375.simulator.model.EventChoice;
import com.ense375.simulator.model.LifeEvent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Data-driven JSON Event Engine loader.
 * Parses events.json using pure standard Java (zero external jar dependencies)
 * so test suites run reproducibly in any environment.
 */
public class EventRepository {

    public List<LifeEvent> loadEventsFromResource(String resourcePath) {
        InputStream stream = getClass().getClassLoader().getResourceAsStream(resourcePath);
        if (stream == null) {
            throw new IllegalArgumentException("JSON resource not found: " + resourcePath);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String json = reader.lines().collect(Collectors.joining("\n"));
            return parseEventsJson(json);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read JSON events: " + resourcePath, e);
        }
    }

    public List<LifeEvent> parseEventsJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException("Event JSON payload cannot be empty.");
        }
        List<LifeEvent> events = new ArrayList<>();
        Pattern eventBlockPattern = Pattern.compile(
                "\\{\\s*\"id\"\\s*:\\s*\"(.*?)\"\\s*,\\s*" +
                "\"title\"\\s*:\\s*\"(.*?)\"\\s*,\\s*" +
                "\"description\"\\s*:\\s*\"(.*?)\"\\s*,\\s*" +
                "\"minAge\"\\s*:\\s*(-?\\d+)\\s*,\\s*" +
                "\"maxAge\"\\s*:\\s*(-?\\d+)\\s*,\\s*" +
                "\"choices\"\\s*:\\s*\\[(.*?)\\]\\s*\\}",
                Pattern.DOTALL
        );

        Matcher eventMatcher = eventBlockPattern.matcher(json);
        while (eventMatcher.find()) {
            String id = eventMatcher.group(1);
            String title = eventMatcher.group(2);
            String description = eventMatcher.group(3);
            int minAge = Integer.parseInt(eventMatcher.group(4));
            int maxAge = Integer.parseInt(eventMatcher.group(5));
            String choicesBlock = eventMatcher.group(6);

            List<EventChoice> choices = parseChoices(choicesBlock);
            if (!choices.isEmpty()) {
                events.add(new LifeEvent(id, title, description, minAge, maxAge, choices));
            }
        }
        if (events.isEmpty()) {
            throw new IllegalArgumentException("No valid LifeEvent entries found in JSON.");
        }
        return events;
    }

    private List<EventChoice> parseChoices(String choicesBlock) {
        List<EventChoice> choices = new ArrayList<>();
        Pattern choicePattern = Pattern.compile(
                "\\{\\s*\"label\"\\s*:\\s*\"(.*?)\"\\s*,\\s*" +
                "\"minTreasuryRequired\"\\s*:\\s*(-?\\d+)\\s*,\\s*" +
                "\"treasuryDelta\"\\s*:\\s*(-?\\d+)\\s*,\\s*" +
                "\"energyDelta\"\\s*:\\s*(-?\\d+)\\s*,\\s*" +
                "\"reputationDelta\"\\s*:\\s*(-?\\d+)\\s*,\\s*" +
                "\"unrestDelta\"\\s*:\\s*(-?\\d+)\\s*,\\s*" +
                "\"outcomeSummary\"\\s*:\\s*\"(.*?)\"\\s*\\}",
                Pattern.DOTALL
        );

        Matcher m = choicePattern.matcher(choicesBlock);
        while (m.find()) {
            choices.add(new EventChoice(
                    m.group(1),
                    Integer.parseInt(m.group(2)),
                    Integer.parseInt(m.group(3)),
                    Integer.parseInt(m.group(4)),
                    Integer.parseInt(m.group(5)),
                    Integer.parseInt(m.group(6)),
                    m.group(7)
            ));
        }
        return choices;
    }
}
