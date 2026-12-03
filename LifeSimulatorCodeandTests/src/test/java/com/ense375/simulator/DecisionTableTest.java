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
 * Covers Testing Method 6: Decision Table Testing
 * Tests combinations of Conditions (C1: Action Type, C2: Treasury Threshold, C3: Energy Threshold, C4: Bonus Effort)
 * against expected Actions/Outcomes.
 */
public class DecisionTableTest {

    private List<LifeEvent> deck;

    @BeforeEach
    void setUp() {
        deck = new EventRepository().loadEventsFromResource("events.json");
    }

    @Test
    @DisplayName("DT-Rule 1: Action 1 + Energy >= 25 + Bonus Effort = Overtime Harvest")
    void testRule1_TaxOvertimeSuccess() {
        PlayerState s = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        s.setEnergy(30);
        SimulationController c = new SimulationController(s, deck);

        String out = c.processAnnualAction(1, true);
        assertEquals("Collected heavy harvest taxes with overtime levies.", out);
    }

    @Test
    @DisplayName("DT-Rule 2: Action 1 + Energy < 25 + Bonus Effort = Falls back to Standard Harvest")
    void testRule2_TaxOvertimeDowngradedOnLowEnergy() {
        PlayerState s = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        s.setEnergy(20);
        SimulationController c = new SimulationController(s, deck);

        String out = c.processAnnualAction(1, true);
        assertEquals("Collected standard seasonal territory taxes.", out);
    }

    @Test
    @DisplayName("DT-Rule 3: Action 2 + Treasury < 30 = Action Blocked")
    void testRule3_CivicAidBlocked() {
        PlayerState s = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        s.setTreasury(29);
        SimulationController c = new SimulationController(s, deck);

        assertTrue(c.processAnnualAction(2, true).contains("Insufficient treasury"));
    }

    @Test
    @DisplayName("DT-Rule 4: Action 2 + Treasury in [30, 49] + Bonus Effort = Standard Civic Aid")
    void testRule4_CivicAidMidTreasury() {
        PlayerState s = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        s.setTreasury(45);
        SimulationController c = new SimulationController(s, deck);

        assertEquals("Funded local civic aid and reduced public unrest.", c.processAnnualAction(2, true));
    }

    @Test
    @DisplayName("DT-Rule 5: Action 2 + Treasury >= 50 + Bonus Effort = Grand Festival")
    void testRule5_CivicAidHighTreasury() {
        PlayerState s = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        s.setTreasury(50);
        SimulationController c = new SimulationController(s, deck);

        assertEquals("Hosted a grand clan festival and funded public granaries.", c.processAnnualAction(2, true));
    }

    @Test
    @DisplayName("DT-Rule 6: Action 4 + Treasury >= 15 + Energy < 15 = Diplomacy Blocked")
    void testRule6_DiplomacyBlockedLowEnergy() {
        PlayerState s = new PlayerState("Keta", Clan.ARIAN, Territory.ANOSYA);
        s.setTreasury(50);
        s.setEnergy(10);
        SimulationController c = new SimulationController(s, deck);

        assertTrue(c.processAnnualAction(4, false).contains("Insufficient gold or energy"));
    }
}
