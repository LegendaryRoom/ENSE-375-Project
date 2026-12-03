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
 * Covers Testing Methods 7 & 8:
 *   7. State Transition Testing (APPRENTICE -> STEWARD -> ELDER -> RETIRED / EXILED / FALLEN)
 *   8. Use Case Testing (End-to-End Steward Career & Survival Scenarios)
 */
public class StateAndUseCaseTest {

    // --- 7. STATE TRANSITION TESTING ---

    @Test
    @DisplayName("ST-01: Full happy-path lifecycle progression APPRENTICE -> STEWARD -> ELDER -> RETIRED")
    void testHappyPathLifecycleTransitions() {
        PlayerState state = new PlayerState("Keta", Clan.CARLE, Territory.ARIWUD);
        assertEquals(LifeStage.APPRENTICE, state.getStage());

        // Advance 7 years -> Age 25 (STEWARD)
        for (int i = 0; i < 7; i++) state.advanceYear();
        assertEquals(25, state.getAge());
        assertEquals(LifeStage.STEWARD, state.getStage());

        // Advance 25 years -> Age 50 (ELDER)
        for (int i = 0; i < 25; i++) state.advanceYear();
        assertEquals(50, state.getAge());
        assertEquals(LifeStage.ELDER, state.getStage());

        // Advance 15 years -> Age 65 (RETIRED)
        for (int i = 0; i < 15; i++) state.advanceYear();
        assertEquals(65, state.getAge());
        assertEquals(LifeStage.RETIRED, state.getStage());
        assertTrue(state.isTerminal());
    }

    @Test
    @DisplayName("ST-02: Transition from STEWARD to EXILED when Reputation drops to 0")
    void testTransitionToExiledOnZeroReputation() {
        PlayerState state = new PlayerState("Keta", Clan.CARLE, Territory.ARIWUD);
        state.setAge(30);
        assertEquals(LifeStage.STEWARD, state.getStage());

        state.applyDeltas(0, 0, -100, 0);
        assertEquals(0, state.getReputation());
        assertEquals(LifeStage.EXILED, state.getStage());
    }

    // --- 8. USE CASE TESTING ---

    @Test
    @DisplayName("UC-01: Balanced Stewardship Use Case — Surviving to Peaceful Retirement")
    void testUseCase1_BalancedStewardshipToRetirement() {
        List<LifeEvent> deck = new EventRepository().loadEventsFromResource("events.json");
        PlayerState state = new PlayerState("Keta", Clan.FLIN, Territory.ANOSYA);
        SimulationController controller = new SimulationController(state, deck);

        // Simulate 47 years (Age 18 -> 65) alternating sustainable actions & safe event choices
        while (!state.isTerminal()) {
            if (state.getEnergy() < 45) {
                controller.processAnnualAction(3, false); // Rest
            } else if (state.getUnrest() > 35 && state.getTreasury() >= 30) {
                controller.processAnnualAction(2, false); // Civic Aid
            } else {
                controller.processAnnualAction(1, false); // Collect Taxes
            }

            if (!state.isTerminal()) {
                LifeEvent event = controller.getNextEventForCurrentTurn();
                // Pick choice 1 if choice 0 requires gold we don't have
                int choiceIdx = (state.getTreasury() >= event.getChoices().get(0).getMinTreasuryRequired()) ? 0 : 1;
                controller.resolveEventChoice(event, choiceIdx);
            }
        }

        assertEquals(LifeStage.RETIRED, state.getStage());
        assertEquals(65, state.getAge());
        assertTrue(state.getTreasury() > 0);
    }

    @Test
    @DisplayName("UC-02: Reckless Over-Taxation Use Case — Ends in EXILED or FALLEN")
    void testUseCase2_RecklessTaxationLeadsToCollapse() {
        List<LifeEvent> deck = new EventRepository().loadEventsFromResource("events.json");
        PlayerState state = new PlayerState("Keta", Clan.ALEEN, Territory.ITKASARA);
        SimulationController controller = new SimulationController(state, deck);

        while (!state.isTerminal()) {
            controller.processAnnualAction(1, true); // Relentless heavy taxation
            if (!state.isTerminal()) {
                LifeEvent event = controller.getNextEventForCurrentTurn();
                controller.resolveEventChoice(event, 1);
            }
        }

        assertTrue(state.getStage() == LifeStage.FALLEN || state.getStage() == LifeStage.EXILED);
        assertTrue(state.getAge() < 65);
    }
}
