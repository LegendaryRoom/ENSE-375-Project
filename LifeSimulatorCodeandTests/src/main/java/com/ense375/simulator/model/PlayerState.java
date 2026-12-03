package com.ense375.simulator.model;

/**
 * Core Model class holding deterministic player and territory metrics.
 * Clamps bounded stats (Energy, Reputation, Unrest) to [0, 100] and manages LifeStage transitions.
 */
public class PlayerState {
    private final String stewardName;
    private final Clan clan;
    private Territory territory;
    private int age;
    private int turn;
    private int treasury;   // Gold crowns (>= 0 allowed; negative triggers debt penalty)
    private int energy;     // Bounded [0, 100]
    private int reputation; // Bounded [0, 100]
    private int unrest;     // Bounded [0, 100]
    private LifeStage stage;

    public PlayerState(String stewardName, Clan clan, Territory territory) {
        if (stewardName == null || stewardName.trim().isEmpty()) {
            throw new IllegalArgumentException("Steward name cannot be empty.");
        }
        if (clan == null || territory == null) {
            throw new IllegalArgumentException("Clan and Territory must be specified.");
        }
        this.stewardName = stewardName.trim();
        this.clan = clan;
        this.territory = territory;
        this.age = 18;
        this.turn = 1;
        this.treasury = clan.getInitialTreasury();
        this.energy = clan.getInitialEnergy();
        this.reputation = clan.getInitialReputation();
        this.unrest = clan.getInitialUnrest();
        this.stage = LifeStage.APPRENTICE;
    }

    public static int clamp(int value, int min, int max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    public void applyDeltas(int dTreasury, int dEnergy, int dReputation, int dUnrest) {
        this.treasury += dTreasury;
        this.energy = clamp(this.energy + dEnergy, 0, 100);
        this.reputation = clamp(this.reputation + dReputation, 0, 100);
        this.unrest = clamp(this.unrest + dUnrest, 0, 100);
        evaluateLifeStage();
    }

    public void advanceYear() {
        if (!isTerminal()) {
            this.age++;
            this.turn++;
            evaluateLifeStage();
        }
    }

    /**
     * Deterministic state machine governing lifecycle transitions.
     */
    public void evaluateLifeStage() {
        if (this.energy <= 0) {
            this.stage = LifeStage.FALLEN;
        } else if (this.unrest >= 100 || this.reputation <= 0) {
            this.stage = LifeStage.EXILED;
        } else if (this.age >= 65) {
            this.stage = LifeStage.RETIRED;
        } else if (this.age >= 50) {
            this.stage = LifeStage.ELDER;
        } else if (this.age >= 25) {
            this.stage = LifeStage.STEWARD;
        } else {
            this.stage = LifeStage.APPRENTICE;
        }
    }

    public boolean isTerminal() {
        return stage == LifeStage.RETIRED || stage == LifeStage.EXILED || stage == LifeStage.FALLEN;
    }

    public String getStewardName() { return stewardName; }
    public Clan getClan() { return clan; }
    public Territory getTerritory() { return territory; }
    public void setTerritory(Territory territory) {
        if (territory != null) this.territory = territory;
    }
    public int getAge() { return age; }
    public void setAge(int age) {
        this.age = Math.max(18, age);
        evaluateLifeStage();
    }
    public int getTurn() { return turn; }
    public int getTreasury() { return treasury; }
    public void setTreasury(int treasury) { this.treasury = treasury; }
    public int getEnergy() { return energy; }
    public void setEnergy(int energy) {
        this.energy = clamp(energy, 0, 100);
        evaluateLifeStage();
    }
    public int getReputation() { return reputation; }
    public void setReputation(int reputation) {
        this.reputation = clamp(reputation, 0, 100);
        evaluateLifeStage();
    }
    public int getUnrest() { return unrest; }
    public void setUnrest(int unrest) {
        this.unrest = clamp(unrest, 0, 100);
        evaluateLifeStage();
    }
    public LifeStage getStage() { return stage; }
}
