package com.ense375.simulator.controller;

import com.ense375.simulator.model.EventChoice;
import com.ense375.simulator.model.LifeEvent;
import com.ense375.simulator.model.PlayerState;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Core Controller orchestrating deterministic turn actions, event resolution,
 * and state progression in strict MVC separation.
 */
public class SimulationController {
    private final PlayerState state;
    private final List<LifeEvent> eventDeck;

    public SimulationController(PlayerState state, List<LifeEvent> eventDeck) {
        if (state == null || eventDeck == null || eventDeck.isEmpty()) {
            throw new IllegalArgumentException("PlayerState and non-empty eventDeck are required.");
        }
        this.state = state;
        this.eventDeck = eventDeck;
    }

    /**
     * PRIMARY WHITE-BOX TARGET FUNCTION (Used for Path Testing & Data-Flow Testing).
     * Processes a player's annual lifestyle/stewardship action deterministically.
     *
     * Action Codes:
     *   1 = Collect Territory Taxes (gain gold + territory bonus, increases unrest, drains energy)
     *   2 = Civic Festival & Aid (spends gold, boosts reputation, reduces unrest)
     *   3 = Rest & Meditation (restores energy, minor unrest reduction, small upkeep cost)
     *   4 = Royal Study & Diplomacy (costs gold & energy, boosts reputation)
     *
     * @param actionCode integer menu choice (1..4)
     * @param bonusEffort boolean flag indicating extra overtime effort
     * @return human-readable summary of the action outcome
     */
    public String processAnnualAction(int actionCode, boolean bonusEffort) {
        if (state.isTerminal()) {
            return "Simulation has ended in stage: " + state.getStage();
        }

        int dTreasury = 0;
        int dEnergy = 0;
        int dReputation = 0;
        int dUnrest = 0;
        String summary;

        if (actionCode == 1) {
            // Tax & Harvest Collection
            dTreasury = 25 + state.getTerritory().getHarvestYieldBonus();
            dEnergy = -12;
            dReputation = -3;
            dUnrest = 8 + state.getTerritory().getBaseRiskModifier();
            if (bonusEffort && state.getEnergy() >= 25) {
                dTreasury += 15;
                dEnergy -= 8;
                dUnrest += 5;
                summary = "Collected heavy harvest taxes with overtime levies.";
            } else {
                summary = "Collected standard seasonal territory taxes.";
            }
        } else if (actionCode == 2) {
            // Civic Aid & Infrastructure
            if (state.getTreasury() < 30) {
                return "Insufficient treasury (requires 30 gold) to host Civic Aid.";
            }
            dTreasury = -30;
            dEnergy = -10;
            dReputation = 12;
            dUnrest = -15;
            if (bonusEffort && state.getTreasury() >= 50) {
                dTreasury -= 20;
                dReputation += 8;
                dUnrest -= 7;
                summary = "Hosted a grand clan festival and funded public granaries.";
            } else {
                summary = "Funded local civic aid and reduced public unrest.";
            }
        } else if (actionCode == 3) {
            // Rest & Recovery
            dTreasury = -5;
            dEnergy = 25;
            dReputation = 0;
            dUnrest = -4;
            if (bonusEffort) {
                dEnergy += 10;
                dTreasury -= 5;
                summary = "Took an extended retreat in the sanctuary to recover stamina.";
            } else {
                summary = "Rested at the manor and recovered stamina.";
            }
        } else if (actionCode == 4) {
            // Governance & Diplomacy
            if (state.getTreasury() < 15 || state.getEnergy() < 15) {
                return "Insufficient gold or energy for diplomatic council.";
            }
            dTreasury = -15;
            dEnergy = -15;
            dReputation = 10;
            dUnrest = -3;
            summary = "Attended the High Council and strengthened clan standing.";
        } else {
            return "Invalid action code: " + actionCode;
        }

        state.applyDeltas(dTreasury, dEnergy, dReputation, dUnrest);
        return summary;
    }

    /**
     * Selects the deterministic LifeEvent matching the current turn and player age.
     */
    public LifeEvent getNextEventForCurrentTurn() {
        int currentAge = state.getAge();
        List<LifeEvent> eligible = eventDeck.stream()
                .filter(e -> currentAge >= e.getMinAge() && currentAge <= e.getMaxAge())
                .collect(Collectors.toList());

        if (eligible.isEmpty()) {
            return eventDeck.get(0);
        }
        int index = Math.abs((state.getTurn() - 1) % eligible.size());
        return eligible.get(index);
    }

    /**
     * Applies a chosen option from a LifeEvent and advances the simulation year.
     */
    public String resolveEventChoice(LifeEvent event, int choiceIndex) {
        if (state.isTerminal()) {
            return "Cannot resolve events after simulation end.";
        }
        if (event == null || choiceIndex < 0 || choiceIndex >= event.getChoices().size()) {
            return "Invalid event choice selection.";
        }
        EventChoice choice = event.getChoices().get(choiceIndex);
        if (state.getTreasury() < choice.getMinTreasuryRequired()) {
            return "Insufficient gold (" + choice.getMinTreasuryRequired() + " required) for: " + choice.getLabel();
        }
        state.applyDeltas(
                choice.getTreasuryDelta(),
                choice.getEnergyDelta(),
                choice.getReputationDelta(),
                choice.getUnrestDelta()
        );
        state.advanceYear();
        return choice.getOutcomeSummary();
    }

    public PlayerState getState() {
        return state;
    }
}
