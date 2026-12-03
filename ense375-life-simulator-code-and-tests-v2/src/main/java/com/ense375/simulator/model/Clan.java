package com.ense375.simulator.model;

/**
 * Represents the playable clans in the Territory & Life Simulator.
 * Single-clan selection avoids the combinatorial state explosion of multi-clan control.
 */
public enum Clan {
    ARIAN("Arian", 120, 85, 65, 20),
    JATA("Jata", 100, 90, 60, 25),
    ALEEN("Aleen", 140, 75, 70, 30),
    FLIN("Flin", 110, 80, 75, 15),
    CARLE("Carle", 130, 80, 65, 25);

    private final String displayName;
    private final int initialTreasury;
    private final int initialEnergy;
    private final int initialReputation;
    private final int initialUnrest;

    Clan(String displayName, int initialTreasury, int initialEnergy, int initialReputation, int initialUnrest) {
        this.displayName = displayName;
        this.initialTreasury = initialTreasury;
        this.initialEnergy = initialEnergy;
        this.initialReputation = initialReputation;
        this.initialUnrest = initialUnrest;
    }

    public String getDisplayName() { return displayName; }
    public int getInitialTreasury() { return initialTreasury; }
    public int getInitialEnergy() { return initialEnergy; }
    public int getInitialReputation() { return initialReputation; }
    public int getInitialUnrest() { return initialUnrest; }
}
