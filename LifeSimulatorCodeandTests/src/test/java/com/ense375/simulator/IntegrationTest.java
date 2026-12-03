package com.ense375.simulator;

import com.ense375.simulator.controller.EventRepository;
import com.ense375.simulator.controller.SimulationController;
import com.ense375.simulator.model.Clan;
import com.ense375.simulator.model.LifeEvent;
import com.ense375.simulator.model.PlayerState;
import com.ense375.simulator.model.Territory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Covers Testing Method 3: Integration Testing
 * Integrates EventRepository (JSON parser) + PlayerState (Model) + SimulationController (Controller).
 */
public class IntegrationTest {

    @Test
    @DisplayName("IT-01: EventRepository loads events.json and feeds SimulationController turn resolution")
    void testRepositoryControllerModelIntegration() {
        EventRepository repo = new EventRepository();
        List<LifeEvent> events = repo.loadEventsFromResource("events.json");
        assertEquals(3, events.size());

        PlayerState state = new PlayerState("Keta", Clan.JATA, Territory.ARIWUD);
        SimulationController controller = new SimulationController(state, events);

        // Turn 1: Fetch event from JSON repository and resolve choice 0
        LifeEvent turn1Event = controller.getNextEventForCurrentTurn();
        assertEquals("EVT_01", turn1Event.getId());

        String outcome = controller.resolveEventChoice(turn1Event, 0);
        assertEquals("Tariffs enriched the treasury while keeping trade orderly.", outcome);

        // Verify integrated state updates across PlayerState
        assertEquals(19, state.getAge());
        assertEquals(2, state.getTurn());
        assertEquals(120, state.getTreasury()); // 100 + 20
        assertEquals(85, state.getEnergy());    // 90 - 5
        assertEquals(62, state.getReputation()); // 60 + 2
        assertEquals(27, state.getUnrest());     // 25 + 2
    }

    @Test
    @DisplayName("IT-02: Multi-turn event rotation across JSON event deck")
    void testMultiTurnEventDeckIntegration() {
        EventRepository repo = new EventRepository();
        List<LifeEvent> events = repo.loadEventsFromResource("events.json");
        PlayerState state = new PlayerState("Keta", Clan.ALEEN, Territory.ANOSYA);
        SimulationController controller = new SimulationController(state, events);

        LifeEvent e1 = controller.getNextEventForCurrentTurn();
        controller.resolveEventChoice(e1, 1); // Advances to turn 2, age 19

        LifeEvent e2 = controller.getNextEventForCurrentTurn();
        assertEquals("EVT_02", e2.getId());
        controller.resolveEventChoice(e2, 0); // Advances to turn 3, age 20

        assertEquals(20, state.getAge());
        assertEquals(3, state.getTurn());
    }
}
