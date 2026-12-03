package com.ense375.simulator;

import com.ense375.simulator.controller.EventRepository;
import com.ense375.simulator.controller.SimulationController;
import com.ense375.simulator.model.Clan;
import com.ense375.simulator.model.LifeEvent;
import com.ense375.simulator.model.PlayerState;
import com.ense375.simulator.model.Territory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Covers Testing Methods 1 & 2:
 *   1. White-Box Path Testing (Basis Path / Branch Coverage) on SimulationController.processAnnualAction()
 *      10 decision points -> V(G) = 10 + 1 = 11 basis paths (P1 through P11).
 *   2. White-Box Data-Flow Testing (All-Defs / All-Uses / DU-Paths) on dTreasury, dEnergy, dReputation, dUnrest.
 */
public class PathAndDataFlowTest {

    private List<LifeEvent> deck;

    @BeforeEach
    void setUp() {
        deck = new EventRepository().loadEventsFromResource("events.json");
    }

    // --- 1. PATH TESTING (All 11 Basis Paths of processAnnualAction, V(G) = 10 + 1 = 11) ---

    @Test
    @DisplayName("Path P1: Terminal state guard exits immediately")
    void testPath1_TerminalGuard() {
        PlayerState state = new PlayerState("Keta", Clan.ARIAN, Territory.ARIWUD);
        state.setEnergy(0); // Triggers FALLEN terminal stage
        SimulationController controller = new SimulationController(state, deck);

        String result = controller.processAnnualAction(1, false);
        assertTrue(result.contains("Simulation has ended"));
    }

    @Test
    @DisplayName("Path P2: Action 1 (Taxes) with bonusEffort = true and Energy >= 25")
    void testPath2_Action1_BonusEffortTrue() {
        PlayerState state = new PlayerState("Keta", Clan.ARIAN, Territory.ARIWUD);
        SimulationController controller = new SimulationController(state, deck);

        String result = controller.processAnnualAction(1, true);
        assertEquals("Collected heavy harvest taxes with overtime levies.", result);
        assertEquals(175, state.getTreasury()); // 120 + (25 + 15 + 15)
        assertEquals(65, state.getEnergy());    // 85 - 12 - 8
    }

    @Test
    @DisplayName("Path P3: Action 1 (Taxes) with bonusEffort = false")
    void testPath3_Action1_StandardEffort() {
        PlayerState state = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        SimulationController controller = new SimulationController(state, deck);

        String result = controller.processAnnualAction(1, false);
        assertEquals("Collected standard seasonal territory taxes.", result);
        assertEquals(155, state.getTreasury()); // 120 + (25 + 10)
    }

    @Test
    @DisplayName("Path P4: Action 2 (Civic Aid) rejected when Treasury < 30")
    void testPath4_Action2_InsufficientTreasury() {
        PlayerState state = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        state.setTreasury(20);
        SimulationController controller = new SimulationController(state, deck);

        String result = controller.processAnnualAction(2, false);
        assertTrue(result.contains("Insufficient treasury"));
        assertEquals(20, state.getTreasury());
    }

    @Test
    @DisplayName("Path P5: Action 2 (Civic Aid) with bonusEffort = true and Treasury >= 50")
    void testPath5_Action2_GrandFestival() {
        PlayerState state = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        SimulationController controller = new SimulationController(state, deck);

        String result = controller.processAnnualAction(2, true);
        assertEquals("Hosted a grand clan festival and funded public granaries.", result);
        assertEquals(70, state.getTreasury());   // 120 - 30 - 20
        assertEquals(85, state.getReputation()); // 65 + 12 + 8
    }

    @Test
    @DisplayName("Path P6: Action 2 (Civic Aid) with bonusEffort = false")
    void testPath6_Action2_StandardAid() {
        PlayerState state = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        SimulationController controller = new SimulationController(state, deck);

        String result = controller.processAnnualAction(2, false);
        assertEquals("Funded local civic aid and reduced public unrest.", result);
        assertEquals(90, state.getTreasury());
    }

    @Test
    @DisplayName("Path P7: Action 3 (Rest) with bonusEffort = true")
    void testPath7_Action3_ExtendedRetreat() {
        PlayerState state = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        state.setEnergy(40);
        SimulationController controller = new SimulationController(state, deck);

        String result = controller.processAnnualAction(3, true);
        assertEquals("Took an extended retreat in the sanctuary to recover stamina.", result);
        assertEquals(75, state.getEnergy());   // 40 + 25 + 10
        assertEquals(110, state.getTreasury()); // 120 - 5 - 5
    }

    @Test
    @DisplayName("Path P8: Action 3 (Rest) with bonusEffort = false")
    void testPath8_Action3_StandardRest() {
        PlayerState state = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        state.setEnergy(50);
        SimulationController controller = new SimulationController(state, deck);

        String result = controller.processAnnualAction(3, false);
        assertEquals("Rested at the manor and recovered stamina.", result);
        assertEquals(75, state.getEnergy());
    }

    @Test
    @DisplayName("Path P9: Action 4 (Diplomacy) rejected when Treasury < 15 or Energy < 15")
    void testPath9_Action4_InsufficientResources() {
        PlayerState lowState = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        lowState.setTreasury(10);
        SimulationController lowCtrl = new SimulationController(lowState, deck);

        String result = lowCtrl.processAnnualAction(4, false);
        assertTrue(result.contains("Insufficient gold or energy"));
        assertEquals(10, lowState.getTreasury());
    }

    @Test
    @DisplayName("Path P10: Action 4 (Diplomacy) accepted when Treasury >= 15 and Energy >= 15")
    void testPath10_Action4_Success() {
        PlayerState okState = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        SimulationController okCtrl = new SimulationController(okState, deck);

        String result = okCtrl.processAnnualAction(4, false);
        assertEquals("Attended the High Council and strengthened clan standing.", result);
        assertEquals(75, okState.getReputation());
        assertEquals(105, okState.getTreasury());
    }

    @Test
    @DisplayName("Path P11: Invalid action code branch")
    void testPath11_InvalidActionCode() {
        PlayerState state = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        SimulationController controller = new SimulationController(state, deck);

        String result = controller.processAnnualAction(99, false);
        assertEquals("Invalid action code: 99", result);
    }

    // --- 2. DATA-FLOW TESTING (DU-Path verification for dTreasury, dEnergy, dUnrest) ---

    @Test
    @DisplayName("DU-Path Check: dEnergy defined in Action 1, refined in bonus branch, used in applyDeltas")
    void testDataFlow_EnergyDefUseChain() {
        PlayerState state = new PlayerState("Oreta", Clan.FLIN, Territory.ITKASARA);
        SimulationController controller = new SimulationController(state, deck);

        controller.processAnnualAction(1, true);
        assertEquals(60, state.getEnergy());  // 80 - 12 - 8
        assertEquals(38, state.getUnrest());  // 15 + (8 + 10) + 5
    }
}
