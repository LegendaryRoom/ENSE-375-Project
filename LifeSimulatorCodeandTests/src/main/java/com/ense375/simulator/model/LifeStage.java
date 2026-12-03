package com.ense375.simulator.model;

/**
 * Finite-state lifecycle stages used in State Transition validation.
 */
public enum LifeStage {
    APPRENTICE, // Age 18-24
    STEWARD,    // Age 25-49
    ELDER,      // Age 50-64
    RETIRED,    // Age >= 65 (Victory / Peaceful Retirement)
    EXILED,     // Unrest >= 100 or Reputation <= 0 (Failure state)
    FALLEN      // Energy <= 0 (Exhaustion / Health collapse failure state)
}
