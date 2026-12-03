package com.ense375.simulator.model;

/**
 * Represents a single deterministic choice option inside a LifeEvent.
 */
public class EventChoice {
    private final String label;
    private final int minTreasuryRequired;
    private final int treasuryDelta;
    private final int energyDelta;
    private final int reputationDelta;
    private final int unrestDelta;
    private final String outcomeSummary;

    public EventChoice(String label, int minTreasuryRequired, int treasuryDelta,
                       int energyDelta, int reputationDelta, int unrestDelta, String outcomeSummary) {
        this.label = label;
        this.minTreasuryRequired = minTreasuryRequired;
        this.treasuryDelta = treasuryDelta;
        this.energyDelta = energyDelta;
        this.reputationDelta = reputationDelta;
        this.unrestDelta = unrestDelta;
        this.outcomeSummary = outcomeSummary;
    }

    public String getLabel() { return label; }
    public int getMinTreasuryRequired() { return minTreasuryRequired; }
    public int getTreasuryDelta() { return treasuryDelta; }
    public int getEnergyDelta() { return energyDelta; }
    public int getReputationDelta() { return reputationDelta; }
    public int getUnrestDelta() { return unrestDelta; }
    public String getOutcomeSummary() { return outcomeSummary; }
}
