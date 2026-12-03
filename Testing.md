
**Software Test Plan and Verification Report**

Life and Territory Simulator

| **Project** | Life and Territory Simulator |
| --- | --- |
| **Course** | ENSE 375 – Software Testing and Validation, University of Regina |
| **Test Framework** | JUnit 5 (org.junit.jupiter) on Java 17 |
| **Test Execution** | Visual Studio Code test runner or _mvn test_ |
| **Suite Size** | 30 automated test cases |

# Test Approach and System Architecture

To ensure that every automated test produces the same result on every run, without depending on keyboard input from the console, the game is divided into three independent layers following the Model–View–Controller (MVC) pattern:

- **Model** (PlayerState, Clan, Territory, LifeStage, LifeEvent, EventChoice): stores the player’s attributes (treasury, energy, reputation, unrest and age), keeps every statistic within the range \[0, 100\], and determines whether the player has retired or lost the game.
- **Controller** (SimulationController, EventRepository): executes the player’s yearly actions, loads story events from _events.json_, and updates the player’s statistics when an event choice is selected.
- **View** (ConsoleMenuView, Main): displays the text menus in the terminal and reads keyboard input, keeping all user interaction separate from the game logic.

Because the game logic is isolated from the console, the Model and Controller layers can be tested directly. The complete suite of 30 automated tests runs in a few seconds and covers every testing technique required for ENSE 375, as summarised in Table 1.

| **Category** | **Technique** | **Test Class** | **Test IDs** |
| --- | --- | --- | --- |
| White-box | Basis path testing | PathAndDataFlowTest | P1–P11 |
| White-box | Data-flow testing | PathAndDataFlowTest | dTreasury, dEnergy, dReputation, dUnrest |
| Integration | Component integration | IntegrationTest | IT-01, IT-02 |
| Black-box | Boundary value analysis | BoundaryAndEquivalenceTest | BVA-01 – BVA-04 |
| Black-box | Equivalence class partitioning | BoundaryAndEquivalenceTest | EC-01 – EC-05 |
| Black-box | Decision table testing | DecisionTableTest | DT-Rule 1 – 6 |
| Black-box | State transition testing | StateAndUseCaseTest | ST-01, ST-02 |
| Black-box | Use case testing | StateAndUseCaseTest | UC-01, UC-02 |

_Table 1. Summary of testing techniques applied_

# White-Box Testing

All white-box tests target the method _SimulationController.processAnnualAction(int actionCode, boolean bonusEffort)_, which applies the player’s chosen action for the year.

## Basis Path Testing (PathAndDataFlowTest.java)

**Control Flow: Nodes and Decisions**

- **N1 (Start):** _if (state.isTerminal())_ – checks whether the game has already ended.
- **N2:** stops immediately and returns “Simulation has ended…”.
- **N3:** initialises dTreasury, dEnergy, dReputation and dUnrest to 0.
- **N4:** _if (actionCode == 1)_ – Collect Territory Taxes.
- **N5:** _if (bonusEffort && state.getEnergy()_ ≥ _25)_ – Heavy Overtime Harvest versus Normal Harvest.
- **N6:** _else if (actionCode == 2)_ – Civic Aid and Infrastructure.
- **N7:** guard _if (state.getTreasury() < 30)_ – insufficient gold for Civic Aid.
- **N8:** _if (bonusEffort && state.getTreasury()_ ≥ _50)_ – Grand Festival versus Local Civic Aid.
- **N9:** _else if (actionCode == 3)_ – Rest and Meditation.
- **N10:** _if (bonusEffort)_ – Extended Sanctuary Retreat versus Normal Rest.
- **N11:** _else if (actionCode == 4)_ – High Council Diplomacy.
- **N12:** guard _if (state.getTreasury() < 15 || state.getEnergy() < 15)_ – insufficient gold or energy.
- **N13:** default branch – invalid action code.
- **N14 (End):** calls _state.applyDeltas(dTreasury, dEnergy, dReputation, dUnrest)_ and returns the result message.

**Cyclomatic Complexity**

The method contains ten decision nodes: N1, N4, N5, N6, N7, N8, N9, N10, N11 and N12. Its cyclomatic complexity is therefore:

V(G) = 10 decision points + 1 = **11 independent paths**

Each independent path is exercised by one test method, as shown in Table 2.

| **ID** | **Test Method** | **Path Taken** | **Expected Behaviour** | **Result** |
| --- | --- | --- | --- | --- |
| P1 | testPath1\_ TerminalGuard | N1(T) → N2 | Stops immediately when the game has already ended. | PASS |
| P2 | testPath2\_ Action1\_ BonusEffortTrue | N1(F) → N3 → N4(T) → N5(T) → N14 | Collects heavy harvest taxes (+15 extra gold, −8 extra energy). | PASS |
| P3 | testPath3\_ Action1\_ StandardEffort | N1(F) → N3 → N4(T) → N5(F) → N14 | Collects normal seasonal taxes. | PASS |
| P4 | testPath4\_ Action2\_ InsufficientTreasury | N1(F) → N3 → N4(F) → N6(T) → N7(T) | Blocks Civic Aid when gold is below 30. | PASS |
| P5 | testPath5\_ Action2\_ GrandFestival | N1(F) → N3 → N4(F) → N6(T) → N7(F) → N8(T) → N14 | Holds the Grand Festival (−50 gold, +20 reputation). | PASS |
| P6 | testPath6\_ Action2\_ StandardAid | N1(F) → N3 → N4(F) → N6(T) → N7(F) → N8(F) → N14 | Provides Local Civic Aid (−30 gold, +12 reputation). | PASS |
| P7 | testPath7\_ Action3\_ ExtendedRetreat | N1(F) → N3 → … → N9(T) → N10(T) → N14 | Extended retreat restores +35 energy for 10 gold. | PASS |
| P8 | testPath8\_ Action3\_ StandardRest | N1(F) → N3 → … → N9(T) → N10(F) → N14 | Normal rest restores +25 energy for 5 gold. | PASS |
| **ID** | **Test Method** | **Path Taken** | **Expected Behaviour** | **Result** |
| P9 | testPath9\_ Action4\_ InsufficientResources | N1(F) → N3 → N4(F) → N6(F) → N9(F) → N11(T) → N12(T) | Rejects High Council Diplomacy (“Insufficient gold or energy…”) when gold or energy is below 15. | PASS |
| P10 | testPath10\_ Action4\_ Success | N1(F) → N3 → N4(F) → N6(F) → N9(F) → N11(T) → N12(F) → N14 | High Council Diplomacy succeeds (+10 reputation, −15 gold, −15 energy). | PASS |
| P11 | testPath11\_ InvalidActionCode | N1(F) → N3 → N4(F) → N6(F) → N9(F) → N11(F) → N13 | Returns “Invalid action code: 99” without changing any statistics. | PASS |

_Table 2. Basis path test cases for processAnnualAction()_

## Data-Flow Testing (PathAndDataFlowTest.java)

Data-flow testing tracks where each of the four change variables (dTreasury, dEnergy, dReputation and dUnrest) is defined and used within

_SimulationController.processAnnualAction()_, and verifies that each definition reaches its uses correctly.

| **Variable** | **Definitions (def)** | **Uses (use)** | **du-Paths Tested** | **Result** |
| --- | --- | --- | --- | --- |
| **dTreasury** | N3 (initialised to 0), N4, N5, N6, N8, N9, N10, N11 | N5 (+= 15), N8 (−= 20), N10 (−= 5), N14 (applyDeltas) | (N4 → N5 → N14), (N6 → N8 → N14), (N9 → N10 → N14) | PASS |
| **dEnergy** | N3 (initialised to 0), N4, N5, N6, N9, N10, N11 | N5 (−= 8), N10 (+= 10), N14 (applyDeltas) | (N4 → N5 → N14) in testDataFlow\_ EnergyDefUseChain | PASS |
| **dReputation** | N3 (initialised to 0), N4, N6, N8, N9, N11 | N8 (+= 8), N14 (applyDeltas) | (N6 → N8 → N14) in testPath5\_ Action2\_GrandFestival | PASS |
| **dUnrest** | N3 (initialised to 0), N4, N5, N6, N8, N9, N11 | N5 (+= 5), N8 (−= 7), N14 (applyDeltas) | (N4 → N5 → N14) in testDataFlow\_ EnergyDefUseChain | PASS |

_Table 3. Definition–use coverage of the change variables_

# Integration Testing (IntegrationTest.java)

**Components under test:** EventRepository (JSON reader) ↔ SimulationController (game engine) ↔ PlayerState (player data).

- **IT-01 (testRepositoryControllerModelIntegration):** verifies that

_EventRepository.loadEventsFromResource("events.json")_ loads events EVT\_01 to EVT\_03, passes EVT\_01 to SimulationController, applies choice 0 through _resolveEventChoice()_, and correctly updates PlayerState: age (18 → 19), turn (1 → 2), treasury (100 → 120), energy (90 → 85), reputation (60 → 62) and unrest (25 → 27).

- **IT-02 (testMultiTurnEventDeckIntegration):** verifies that events rotate in order across consecutive years (EVT\_01 on Turn 1 → EVT\_02 on Turn 2) and that statistics accumulate correctly over time.

# Black-Box Validation Testing

## Boundary Value Analysis (BoundaryAndEquivalenceTest.java)

Boundary value analysis tests the exact edges of each valid range (0, 1, 99 and 100), the values just outside it (−1 and 101), and the exact ages at which a steward advances to a new life stage.

| **Test ID** | **Item Under Test** | **Boundary Values** | **Expected Behaviour** | **Result** |
| --- | --- | --- | --- | --- |
| BVA-01 | PlayerState.clamp(val, 0, 100) | −1, 0, 1, 99, 100, 101 | −1 is clamped to 0 and 101 to 100; values from 0 to 100 are unchanged. | PASS |
| BVA-02 | Energy exhaustion limit | 1 (active) vs. 0 (game over) | Energy = 1 remains APPRENTICE; energy = 0 transitions to FALLEN. | PASS |
| BVA-03 | Unrest rebellion limit | 99 (active) vs. 100 (game over) | Unrest = 99 remains APPRENTICE; unrest = 100 transitions to EXILED. | PASS |
| BVA-04 | Life-stage age thresholds | 24/25, 49/50, 64/65 | 24: APPRENTICE; 25: STEWARD; 49: STEWARD; 50: ELDER; 64: ELDER; 65: RETIRED. | PASS |

_Table 4. Boundary value test cases_

## Equivalence Class Partitioning (BoundaryAndEquivalenceTest.java)

Inputs are divided into valid and invalid equivalence classes, and representative values from each class are tested.

| **ID** | **Input Field** | **Equivalence Class** | **Test Values** | **Expected Behaviour** | **Result** |
| --- | --- | --- | --- | --- | --- |
| EC-01 | actionCode | Valid menu options {1, 2, 3, 4} | 1, 2, 3, 4 | Action executes and updates PlayerState. | PASS |
| EC-02 | actionCode | Below range (−∞, 0\] | 0, −5 | Rejected with “Invalid action code: <n>”. | PASS |
| EC-03 | actionCode | Above range \[5, +∞) | 5, 99 | Rejected with “Invalid action code: <n>”. | PASS |
| EC-04 | stewardName | Blank or empty string | “” | Throws IllegalArgumentException. | PASS |
| EC-05 | clan / territory | Missing (null) selection | null | Throws IllegalArgumentException. | PASS |

_Table 5. Equivalence class test cases_

## Decision Table Testing (DecisionTableTest.java)

The decision table combines the chosen action, available gold, available energy and overtime effort to confirm that the correct rule is applied in each case.

| **Condition /** **Outcome** | **Rule 1** | **Rule 2** | **Rule 3** | **Rule 4** | **Rule 5** | **Rule 6** |
| --- | --- | --- | --- | --- | --- | --- |
| **C1: Action** | 1 (Taxes) | 1 (Taxes) | 2 (Civic Aid) | 2 (Civic Aid) | 2 (Civic Aid) | 4 (Diplomacy) |
| **C2: Gold** | Any | Any | < 30 | 30–49 | ≥ 50 | ≥ 15 |
| **C3: Energy** | ≥ 25 | < 25 | Any | Any | Any | < 15 |
| **C4: Overtime** **effort** | True | True | True | True | True | False |
| **Outcome** | Heavy overtime taxes | Normal taxes (fallback) | Blocked: insufficient treasury | Normal Civic Aid | Grand Clan Festival | Blocked: insufficient gold or energy |
| **Result** | PASS | PASS | PASS | PASS | PASS | PASS |

_Table 6. Decision table for annual actions_

## State Transition Testing (StateAndUseCaseTest.java)

Figure 1 shows the life-stage state machine. A steward advances through the active stages as they age, and can reach a game-over state from any active stage if unrest, reputation or energy crosses its limit (see BVA-02 and BVA-03).

```mermaid
flowchart TB
    subgraph Active["Active stages"]
        A["<b>APPRENTICE</b><br/>Ages 18–24"]
        S["<b>STEWARD</b><br/>Ages 25–49"]
        E["<b>ELDER</b><br/>Ages 50–64"]
        A -->|age reaches 25| S
        S -->|age reaches 50| E
    end
    E -->|age reaches 65| R["<b>RETIRED</b><br/>Age 65 – Victory"]
    S -->|unrest reaches 100<br/>or reputation falls to 0| X["<b>EXILED</b><br/>Game over"]
    E -->|energy falls to 0| F["<b>FALLEN</b><br/>Game over"]
    style Active stroke-dasharray: 5 5
```

*Figure 1. Life-stage state transition diagram*
- **ST-01 (testHappyPathLifecycleTransitions):** confirms that a healthy steward advances in order from APPRENTICE → STEWARD (age 25) → ELDER (age 50) → RETIRED

(age 65) and stops cleanly at retirement.

- **ST-02 (testTransitionToExiledOnZeroReputation):** confirms that when reputation drops to 0, the steward immediately transitions from STEWARD to EXILED.

## Use Case Testing (StateAndUseCaseTest.java)

Use case tests simulate complete multi-year playthroughs from the start of the game to its end.

- **UC-01 (testUseCase1\_BalancedStewardshipToRetirement):** simulates a full 47-year career (age 18 to 65) for a steward of Clan Flin in Anosya who balances tax collection, civic aid, rest and event choices. Confirms that the player reaches LifeStage.RETIRED with gold remaining in the treasury.
- **UC-02 (testUseCase2\_RecklessTaxationLeadsToCollapse):** simulates a greedy steward of Clan Aleen in Itkasara who demands heavy overtime taxes (_actionCode = 1, bonusEffort = true_) every year. Confirms that the game ends early, in either the EXILED or FALLEN state, before age 65.

# Conclusion

Every test case documented in this report passed. Together, the white-box, integration and black-box tests verify the game’s core action logic, its data handling between components, its input validation and boundary behaviour, and its complete life-cycle from the first year to retirement or defeat.
