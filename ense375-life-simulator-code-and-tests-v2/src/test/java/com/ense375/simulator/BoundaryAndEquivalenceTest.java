package com.ense375.simulator;

import com.ense375.simulator.controller.EventRepository;
import com.ense375.simulator.controller.SimulationController;
import com.ense375.simulator.model.Clan;
import com.ense375.simulator.model.LifeEvent;
import com.ense375.simulator.model.LifeStage;
import com.ense375.simulator.model.PlayerState;
import com.ense375.simulator.model.Territory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Covers Testing Methods 4 & 5:
 *   4. Boundary Value Analysis (BVA) on bounded metrics [0, 100] and age thresholds (24/25, 49/50, 64/65)
 *   5. Equivalence Class Partitioning (ECP) for valid/invalid action inputs and stat partitions
 */
public class BoundaryAndEquivalenceTest {

    // --- 4. BOUNDARY VALUE ANALYSIS (BVA) ---

    @Test
    @DisplayName("BVA-01: Stat clamping boundaries at -1, 0, 1, 99, 100, 101")
    void testStatClampingBoundaries() {
        assertEquals(0, PlayerState.clamp(-1, 0, 100));
        assertEquals(0, PlayerState.clamp(0, 0, 100));
        assertEquals(1, PlayerState.clamp(1, 0, 100));
        assertEquals(99, PlayerState.clamp(99, 0, 100));
        assertEquals(100, PlayerState.clamp(100, 0, 100));
        assertEquals(100, PlayerState.clamp(101, 0, 100));
    }

    @Test
    @DisplayName("BVA-02: Energy boundary 1 (alive) vs 0 (FALLEN)")
    void testEnergyFailureBoundary() {
        PlayerState state = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        state.setEnergy(1);
        assertEquals(LifeStage.APPRENTICE, state.getStage());
        assertFalse(state.isTerminal());

        state.setEnergy(0);
        assertEquals(LifeStage.FALLEN, state.getStage());
        assertTrue(state.isTerminal());
    }

    @Test
    @DisplayName("BVA-03: Unrest boundary 99 (active) vs 100 (EXILED)")
    void testUnrestFailureBoundary() {
        PlayerState state = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        state.setUnrest(99);
        assertEquals(LifeStage.APPRENTICE, state.getStage());

        state.setUnrest(100);
        assertEquals(LifeStage.EXILED, state.getStage());
    }

    @Test
    @DisplayName("BVA-04: Age lifecycle boundaries 24->25, 49->50, 64->65")
    void testAgeLifecycleBoundaries() {
        PlayerState state = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        state.setAge(24);
        assertEquals(LifeStage.APPRENTICE, state.getStage());

        state.setAge(25);
        assertEquals(LifeStage.STEWARD, state.getStage());

        state.setAge(49);
        assertEquals(LifeStage.STEWARD, state.getStage());

        state.setAge(50);
        assertEquals(LifeStage.ELDER, state.getStage());

        state.setAge(64);
        assertEquals(LifeStage.ELDER, state.getStage());

        state.setAge(65);
        assertEquals(LifeStage.RETIRED, state.getStage());
    }

    // --- 5. EQUIVALENCE CLASS PARTITIONING (ECP) ---

    @Test
    @DisplayName("ECP-01: Invalid Action Partitions (actionCode <= 0 and actionCode >= 5)")
    void testInvalidActionEquivalenceClasses() {
        List<LifeEvent> deck = new EventRepository().loadEventsFromResource("events.json");
        PlayerState state = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        SimulationController controller = new SimulationController(state, deck);

        // Partition EC_INVALID_LOW: actionCode < 1
        assertEquals("Invalid action code: 0", controller.processAnnualAction(0, false));
        assertEquals("Invalid action code: -5", controller.processAnnualAction(-5, true));

        // Partition EC_INVALID_HIGH: actionCode > 4
        assertEquals("Invalid action code: 5", controller.processAnnualAction(5, false));
    }

    @Test
    @DisplayName("ECP-02: Invalid PlayerState construction partitions")
    void testInvalidConstructorEquivalenceClasses() {
        assertThrows(IllegalArgumentException.class, () -> new PlayerState("", Clan.ARIAN, Territory.ANOSYA));
        assertThrows(IllegalArgumentException.class, () -> new PlayerState("Keta", null, Territory.ANOSYA));
        assertThrows(IllegalArgumentException.class, () -> new PlayerState("Keta", Clan.ARIAN, null));
    }
}
