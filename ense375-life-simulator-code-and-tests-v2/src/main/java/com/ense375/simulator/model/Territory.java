package com.ense375.simulator.model;

/**
 * Represents the three named territories where a steward manages resources and life events.
 */
public enum Territory {
    ARIWUD("Ariwud", 15, 5),
    ANOSYA("Anosya", 10, 0),
    ITKASARA("Itkasara", 20, 10);

    private final String displayName;
    private final int harvestYieldBonus;
    private final int baseRiskModifier;

    Territory(String displayName, int harvestYieldBonus, int baseRiskModifier) {
        this.displayName = displayName;
        this.harvestYieldBonus = harvestYieldBonus;
        this.baseRiskModifier = baseRiskModifier;
    }

    public String getDisplayName() { return displayName; }
    public int getHarvestYieldBonus() { return harvestYieldBonus; }
    public int getBaseRiskModifier() { return baseRiskModifier; }
}
