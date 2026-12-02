ENSE 375 – Software Testing and Validation

Project Technical Report: Life and Territory Simulator

**Course:** ENSE 375 – Software Testing and Validation (Fall 2026)

**Institution:** University of Regina

Team Members:

- **David Tandia James-Nwokocha** (200518242)
- **Chiemego Nwokolo**(200513473)
- **Ikechukwu Ogowuihe** (200469736)

Table of Contents

1. Introduction
2. Design Problem
    - 2.1 Problem Definition
    - 2.2 Design Requirements
3. Solution
    - 3.1 Solution 1: Live Multiplayer Party Game
    - 3.2 Solution 2: Multi-Clan "God Mode" Simulator
    - 3.3 Final Solution: Single-Steward MVC Life and Territory Simulator
4. Team Work
5. Project Management
6. Conclusion and Future Work
7. References
8. Appendix: Build, Execution & Test Instructions List of Figures
    - **Figure 1:** MVC Structure and Data Flow for Life and Territory Simulator

- **Figure 2:** Project Timeline (Sept – Dec 2026)

List of Tables

- -   **Table 1:** Comparison of Our Three Design Options (Solutions 1, 2, and 3)
    - **Table 2:** Project Classes and How Each One Was Tested
    - **Table 3:** JUnit 5 Automated Test Results
    - **Table 4:** Team Meeting Logs (Meetings 1–4)
    - **Table 5:** Task List, Predecessors, Slack Time, and Critical Path

1. Introduction

Text-based life-simulation and resource-management games (such as _BitLife_ and _Lagos Life_) are fun because players make choices year by year and see how those choices shape their future. However, most games use random numbers (Math.random()) and mix screen output directly with game rules. When a game produces random results every time it runs, it becomes very hard to write reliable automated software tests.

For our ENSE 375 project, we built **Life and Territory Simulator** in **Java 17** using the

**Model-View-Controller (MVC)** design pattern and **JUnit 5** \[1\], \[2\], \[3\]. Players choose one of five clans (**Arian**, **Jata**, **Aleen**, **Flin**, or **Carle**) and one of three territories (**Ariwud**, **Anosya**, or **Itkasara**), then guide a steward from age 18 to retirement at age 65. Instead of random dice rolls, every action and story event loaded from events.json changes the player's stats using clear, predictable math. This makes the game fun to play and easy to test with all seven ENSE 375 testing methods.

This report covers the problem we set out to solve (Section 2), the three design ideas we compared and the final design (Section 3), our team meetings and project schedule (Sections 4–5), and what we learned and could add next (Section 6). The detailed test plan is in TESTING.md.

1. Design Problem
    1. Problem Definition

Players who enjoy quick, offline strategy and life-sim games want a program that runs smoothly in a terminal without needing a graphics card or an internet connection. At the same time, for a software testing course, our program needed to be predictable and cleanly organized. If the code had too many random events or too many interacting parts at once, we could not+

properly test every branch, boundary, and game state within a two-month semester.

- 1.  Design Requirements
        1. Functions
            1. **Create a Character:** Let the player enter a steward name and pick a starting clan (Arian, Jata, Aleen, Flin, Carle) and territory (Ariwud, Anosya, Itkasara).
            2. **Load Story Events:** Read yearly story events and decision choices from an external JSON file (events.json).
            3. **Run Yearly Actions:** Let the player pick one yearly action (Collect Taxes, Civic Aid, Rest & Meditation, or High Council Diplomacy) and choose whether to put in extra ("overtime") effort.
            4. **Update Player Stats:** Add or subtract points from Treasury (Gold), Energy, Reputation, and Unrest, keeping percentage stats safely between 0 and 100.
            5. **Track Life Stages:** Move the character through life stages (APPRENTICE, STEWARD, ELDER, RETIRED, EXILED, FALLEN) based on their age and current stats.
            6. **Display Menus Safely:** Print clear text menus in the console and catch invalid keyboard entries without crashing.
        2. Objectives
            1. **Predictable Results:** Given the same inputs, the game must always produce the exact same outputs so automated tests never fail at random.
            2. **Clean Separation (MVC):** Keep game rules (Model and Controller) separate from console printing and Scanner input (View).
            3. **Easy to Edit Events:** Store story events in events.json so new scenarios can be added without changing Java code.
            4. **No Extra Setup:** Run with standard Java 17 and zero third-party runtime libraries.
            5. **Simple Controls:** Use clear numbered menus that anyone can play in a standard terminal.
        3. Constraints
            1. **Cost Constraint:** Total cost for tools and software was **$0.00 CAD** (met by using free, open-source JDK 17, JUnit 5, VS Code and GitHub).
            2. **Time Constraint:** Design, coding, testing, and documentation had to be finished within the **2-month ENSE 375 project window** (due December 7, 2026).
            3. **Predictability Constraint:** Game state updates must be **100% deterministic**—no unseeded random numbers were used in state calculations.
            4. **Ethical Constraint:** The game must have no microtransactions, pay-to-win mechanics, or user tracking, and should reward balanced, responsible leadership.
            5. **Security & Access Constraint:** Everything runs locally on the user's machine with no network connections or passwords, and the GitHub repository stayed public for grading.
            6. **Environmental Constraint:** Because the game uses simple text menus instead of heavy 3D graphics, it uses very little CPU power and battery energy.

1. Solution

Before writing our final code, the team compared three different ways to build the game and picked the one that worked best for both gameplay and software testing.

- 1.  Solution 1: Live Multiplayer Party Game
- **What It Was:** Our first idea was a real-time, browser-based multiplayer game where several players join a room over the internet and vote on events at the same time.
- **Why We Rejected It:** When multiple players send actions over a network at the same time, messages can arrive in different orders depending on internet speed. Testing live network connections and race conditions would have been too complicated and risky for a two-month schedule.
    1. Solution 2: Multi-Clan "God Mode" Simulator
- **What It Was:** Next, we considered an offline strategy game where one player controls three entire clans (**Arian**, **Jata**, and **Aleen**) at once—managing armies, trade, and diplomacy across the whole map.
- **Why We Rejected It:** Although making the game offline and turn-based solved the network issue, but controlling three clans at the same time created way too many stat combinations. Writing Decision Tables and Boundary Value tests for three sets of resources at once would have taken far too long.
    1. Final Solution: Single-Steward MVC Life and Territory Simulator
- **What It Was:** Our final design combines the personal life progression of _BitLife_ / _Lagos Life_ with territory resource management. The player controls **one steward** from a chosen clan and territory, starting at Age 18 (APPRENTICE) and trying to reach Retirement at Age 65 (RETIRED). Each year, the player picks one stewardship action and responds to one story event from events.json.

Comparing Our Three Design Options

We scored each option from 1 to 5 (5 = best), giving the highest weight to how easy it is to test and finish on time:

| **Evaluation Factor** | **Weight** | **Solution 1 (Live Multiplayer)** | **Solution 2 (3-Clan God Mode)** | **Solution 3 (Single-Steward MVC)** |
| --- | --- | --- | --- | --- |
| **Predictable & Easy to Retest** | 30% | 1 (0.30) | 4 (1.20) | **5 (1.50)** |
| **Manageable Number of Test Cases** | 25% | 2 (0.50) | 2 (0.50) | **5 (1.25)** |
| **Clean MVC Code Separation** | 20% | 2 (0.40) | 3 (0.60) | **5 (1.00)** |
| **Fits 2-Month Schedule** | 15% | 1 (0.15) | 3 (0.45) | **5 (0.75)** |
| **Fun Gameplay & Story Depth** | 10% | 4 (0.40) | 4 (0.40) | **4 (0.40)** |
| **Total Weighted Score (Max 5.00)** | **100%** | **1.75** | **3.15** | **4.90 (Selected)** |

- -   1.  Components

Our code is split into three clean layers inside package com.ense375.simulator:

## Figure 1: MVC Structure and Data Flow

Our code is split into three clean layers inside the package `com.ense375.simulator`:

```text
+-----------------------------------------------------------------------+
|                          VIEW LAYER (CLI)                             |
|                                                                       |
|   Main.java  <--->  ConsoleMenuView.java                              |
|   (Prints menus & stats; checks that user input is in valid range)    |
+-----------------------------------------------------------------------+
                                   |
                                   v  (Sends chosen action & event choice)
+-----------------------------------------------------------------------+
|                    CONTROLLER & DATA LAYER                            |
|                                                                       |
|   SimulationController.java  <--->  EventRepository.java              |
|                                                                       |
|   (Runs yearly actions, checks      (Reads src/main/resources/        |
|    gold/energy rules, applies        events.json into LifeEvent       |
|    event choice effects)             and EventChoice objects)         |
+-----------------------------------------------------------------------+
                                   |
                                   v  (Updates stats & keeps them 0-100)
+-----------------------------------------------------------------------+
|                         MODEL LAYER (DATA)                            |
|                                                                       |
|   PlayerState.java  |  Clan.java  |  Territory.java                   |
|   LifeStage.java (Life Stages)  |  LifeEvent.java  |  EventChoice.java |
+-----------------------------------------------------------------------+
```

*Figure 1: MVC structure and data flow for Life and Territory Simulator.*

| **File / Class** | **MVC Layer** | **What It Does** | **How We Tested It** |
| --- | --- | --- | --- |
| PlayerState, LifeStage | Model | Tracks treasury, energy, reputation, unrest, and age; keeps stats inside \[0, 100\]; checks if the player retired or lost | Boundary Value Analysis, Equivalence Partitioning, State Transition Testing |
| Clan, Territory | Model | Holds starting gold/energy/reputation/unrest for each clan and harvest/risk bonuses for each territory | Equivalence Class Partitioning, Integration Testing |
| LifeEvent, EventChoice | Model | Stores event titles, descriptions, and stat changes loaded from JSON | Integration Testing, Use Case Testing |
| SimulationController | Controller | Runs processAnnualAction() and resolveEventChoice(), and blocks actions if the player lacks gold or energy | Basis Path Testing (10 paths), Data-Flow Testing, Decision Table Testing |
| EventRepository | Controller/Data | Reads events.json using standard Java classes with zero external JSON libraries | Integration Testing (IT-01, IT-02) |
| ConsoleMenuView, Main | View | Displays menus and player stats in the terminal and validates user numbers | Manual Playtesting & Use Case Checks |

- -   1.  Environmental, Societal, Safety, and Economic Considerations
- **Environmental:** Running a text-based Java program uses very little processing power compared to 3D games, saving electricity and laptop battery life.
- **Societal & Ethical:** The game encourages balanced decision-making. If a player greedily over-taxes their people every year (actionCode = 1, bonusEffort = true), unrest rises quickly and the player is exiled (UC-02). Mixing tax collection with civic aid and rest leads to a successful retirement (UC-01).
    - **Safety & Reliability:** ConsoleMenuView.readIntInRange() catches bad keyboard input (like typing letters instead of numbers) so the program never crashes, and PlayerState.clamp() stops stats from going below 0 or above 100.
    - **Economic:** All tools used (Java 17, JUnit 5, VS Code, GitHub) are completely free ($0.00).
        1. Test Cases and Results

We wrote **29 automated JUnit 5 tests** inside src/test/java/com/ense375/simulator/

covering all seven required testing techniques (full details are in TESTING.md):

## Table 3: JUnit 5 Automated Test Results

| Test File | Testing Techniques Covered | Tests Run | Passed | Failed |
| --- | --- | :---: | :---: | :---: |
| `PathAndDataFlowTest.java` | Basis Path Testing (all 10 paths) & Data-Flow Testing | 11 | 11 | 0 |
| `IntegrationTest.java` | Integration Testing (`EventRepository` + `Controller` + `Model`) | 2 | 2 | 0 |
| `BoundaryAndEquivalenceTest.java` | Boundary Value Analysis (`[0, 100]`, age limits) & Equivalence Partitioning | 6 | 6 | 0 |
| `DecisionTableTest.java` | Decision Table Testing (`DT-Rule 1` to `DT-Rule 6`) | 6 | 6 | 0 |
| `StateAndUseCaseTest.java` | State Transition Testing (`ST-01`, `ST-02`) & Use Case Testing (`UC-01`, `UC-02`) | 4 | 4 | 0 |
| **Total** | **All 7 required ENSE 375 testing methods** | **29** | **29** | **0** |


- -   1.  Limitations
            1. **Text-Only Interface:** The game runs in a console window without graphics or mouse controls.
            2. **Small Event Deck:** The current events.json includes three detailed multi-choice events (EVT\_01–EVT\_03) that repeat in order across turns.
            3. **No Save File:** Progress exists only while the program is running; closing the terminal ends the current session.

1. Team Work
    1. Meeting 1

- **Time:** September 15, 2026, 2:00 PM – 3:00 PM
- **Agenda:** Pick project idea and write the Problem Definition (Section 2.1)

| **Team Member** | **Previous Task** | **Completion State** | **Next Task** |
| --- | --- | --- | --- |
| David Tandia James-Nwokocha | N/A | N/A | Write Section 2.1 Problem Definition |
| Ikechukwu Ogowuihe | N/A | N/A | Research _BitLife_ / _Lagos Life_ turn mechanics |
| Chiemego Nwokolo | N/A | N/A | Create public GitHub repo & check ENSE 375 rubric |

- 1.  Meeting 2
- **Time:** September 22, 2026, 2:00 PM – 3:15 PM
- **Agenda:** Define Requirements & Constraints (Section 2.2) and compare Solutions 1 & 2

| **Team Member** | **Previous Task** | **Completion State** | **Next Task** |
| --- | --- | --- | --- |
| David Tandia James-Nwokocha | Section 2.1 Problem Definition | 100% | Write Functions, Objectives, and Constraints |
| Ikechukwu Ogowuihe | Turn mechanics research | 100% | Write up why Solutions 1 & 2 were rejected |
| Chiemego Nwokolo | GitHub repo setup | 100% | Plan MVC folders and PlayerState fields |

- 1.  Meeting 3
- **Time:** October 6, 2026, 2:00 PM – 3:30 PM
- **Agenda:** Build the Java MVC classes and events.json

| **Team Member** | **Previous Task** | **Completion State** | **Next Task** |
| --- | --- | --- | --- |
| David Tandia James-Nwokocha | Section 2.2 Requirements | 100% | Code SimulationController and events.json loader |

| **Team Member** | **Previous Task** | **Completion State** | **Next Task** |
| --- | --- | --- | --- |
| Ikechukwu Ogowuihe | Solutions 1 & 2 write-up | 100% | Code PlayerState, Clan, Territory, LifeStage |
| Chiemego Nwokolo | MVC folder plan | 100% | Code ConsoleMenuView and Main menu loop |

4.4 Meeting 4

- **Time:** November 28, 2026, 1:30 PM – 3:30 PM
- **Agenda:** Run all 29 JUnit 5 tests and finish TESTING.md and REPORT.md

| **Team Member** | **Previous Task** | **Completion State** | **Next Task** |
| --- | --- | --- | --- |
| David Tandia James-Nwokocha | SimulationController & JSON loader | 100% | Write PathAndDataFlowTest, DecisionTableTest, TESTING.md |
| Ikechukwu Ogowuihe | Model classes | 100% | Write BoundaryAndEquivalenceTe st & StateAndUseCaseTest |
| Chiemego Nwokolo | ConsoleMenuView & Main | 100% | Write IntegrationTest & review REPORT.md |

1. Project Management

Task Breakdown & Critical Path

| **Task ID** | **Task Name** | **Predecessors** | **Days** | **Slack (Days)** | **Critical Path?** |
| --- | --- | --- | --- | --- | --- |
| **T1** | Problem Definition (Sec 2.1) | None | 7 | 0 | **Yes** |
| **T2** | Requirements & Constraints (Sec 2.2) | T1 | 7 | 0 | **Yes** |
| **T3** | Compare Design Options (Sec 3.1–3.2) | T2 | 14 | 0 | **Yes** |
| **T4** | Build Model Classes (PlayerState, Enums) | T3 | 12 | 0 | **Yes** |
| **T5** | Build SimulationController & JSON Loader | T4 | 14 | 0 | **Yes** |
| **T6** | Build ConsoleMenuView and Main | T4 | 10 | 4 | **No** |
| **T7** | Write and run the Junit5 test suite | T5, T6 | 14 | 0 | **Yes** |
| **T8** | Write TESTING.md and REPORT.md | T7 | 6 | 0 | **Yes** |

**Critical Path:** T1 -> T2 -> T3 -> T4 -> T5 -> T7 -> T8 (Total Duration: **74 Days**; Zero Slack).

Project Timeline (Sept 2026 – Dec 2026)

![](images/image-001.png)

_Figure 2: Project timeline (September – December 2026)_

1. Conclusion and Future Work

**Life and Territory Simulator** meets every functional and testing goal for ENSE 375. By designing a single-steward MVC game with deterministic stat rules and a JSON event file, we avoided the network timing issues of Solution 1 and the overly complex state combinations of Solution 2. All **29 automated JUnit 5 tests** across Basis Path, Data-Flow, Integration, Boundary Value Analysis, Equivalence Partitioning, Decision Table, State Transition, and Use Case testing pass reliably.

Future Work

1. **More Story Events:** Add 30+ new age-based and clan-specific events to

events.json.

1. **Save and Load Game:** Save the player's current stats to a JSON file so they can quit and continue later.

3\. **Graphical Interface:** Build a JavaFX or web interface on top of the existing

Simulation Controller without changing any game logic.

- -   -   1.  References

1. P. Ammann and J. Offutt, _Introduction to Software Testing_, 2nd ed. Cambridge, U.K.: Cambridge Univ. Press, 2016.
2. JUnit Team, "JUnit 5 User Guide," 2026. \[Online\]. Available: [hflps://junit.org/junit5/docs/current/user-guide/](https://junit.org/junit5/docs/current/user-guide/)
3. E. Gamma, R. Helm, R. Johnson, and J. Vlissides, _Design Patterns: Elements of Reusable Object-Oriented Software_. Reading, MA, USA: Addison-Wesley, 1994.
    - -   1.  Appendix: Build, Execution & Test Instructions Running the Game (Main.java)

##None

mkdir -p bin

javac -d bin -sourcepath src/main/java src/main/java/com/ense375/simulator/Main.java cp src/main/resources/events.json bin/

java -cp bin com.ense375.simulator.Main

Running the JUnit 5 Tests

In VS Code, open the **Testing** sidebar (beaker icon) and click **Run All Tests** across

com.ense375.simulator, or run mvn test if Maven is installed on your PATH.

