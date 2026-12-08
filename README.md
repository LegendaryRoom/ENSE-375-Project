# Life and Territory Simulator

A text-based life and territory management game written in **Java 17**, built with the **Model-View-Controller (MVC)** pattern and tested with **JUnit 5**. It's our team project for **ENSE 375 – Software Testing and Validation** (University of Regina, Fall 2026).

Pick a clan and a territory, then guide your steward from age 18 to retirement at 65. Every choice changes your stats with fixed, predictable rules: no dice rolls, so every outcome can be tested.

---

## Features

- **Create a character:** name your steward and choose one of 5 clans (**Arian, Jata, Aleen, Flin, Carle**) and one of 3 territories (**Ariwud, Anosya, Itkasara**).
- **Yearly actions:** each year choose **Collect Taxes**, **Civic Aid**, **Rest & Meditation** or **High Council Diplomacy**, with optional overtime effort.
- **Story events:** respond to multi-choice events loaded from `events.json`.
- **Stats:** manage Treasury (Gold), Energy, Reputation and Unrest; percentage stats always stay between 0 and 100.
- **Life stages:** APPRENTICE → STEWARD → ELDER → RETIRED (win), or EXILED / FALLEN (game over).
- **Safe input:** invalid keyboard input is caught, so the game never crashes.
- **Deterministic:** the same inputs always give the same results.

## Tech Stack

| Tool | Purpose |
| --- | --- |
| Java 17 | Language and runtime (no third-party runtime libraries) |
| JUnit 5 | Automated tests |
| Maven | Build and test runner |
| VS Code / Dev Container | Development environment |

---

## Project Structure

```text
.
├── src/
│   ├── main/
│   │   ├── java/com/ense375/simulator/
│   │   │   ├── Main.java                  # View: entry point and game loop
│   │   │   ├── ConsoleMenuView.java       # View: menus, stats display, input checks
│   │   │   ├── SimulationController.java  # Controller: yearly actions and event choices
│   │   │   ├── EventRepository.java       # Controller/Data: reads events.json
│   │   │   ├── PlayerState.java           # Model: stats, age, clamp to [0, 100]
│   │   │   ├── LifeStage.java             # Model: life stages and game-over states
│   │   │   ├── Clan.java                  # Model: starting stats per clan
│   │   │   ├── Territory.java             # Model: harvest and risk bonuses
│   │   │   ├── LifeEvent.java             # Model: a story event
│   │   │   └── EventChoice.java           # Model: one choice and its stat effects
│   │   └── resources/
│   │       └── events.json                # Story events (EVT_01 – EVT_03)
│   └── test/java/com/ense375/simulator/
│       ├── PathAndDataFlowTest.java
│       ├── IntegrationTest.java
│       ├── BoundaryAndEquivalenceTest.java
│       ├── DecisionTableTest.java
│       └── StateAndUseCaseTest.java
├── pom.xml
├── README.md
├── REPORT.md                              # Technical report
└── TESTING.md                             # Test plan
```

## Architecture (MVC)

```text
 View         Main, ConsoleMenuView         reads input, prints menus and stats
   |
   v  chosen action / event choice
 Controller   SimulationController,         applies game rules, loads events.json
              EventRepository
   |
   v  updates stats (kept within 0-100)
 Model        PlayerState, LifeStage, Clan, Territory, LifeEvent, EventChoice
```

The View never changes game data directly, so the game rules can be tested without a console.

---

## Getting Started

### Prerequisites

- **JDK 17** or newer: `java -version`
- **Maven 3.8+**: `mvn -v` (or use VS Code with the *Extension Pack for Java*)

### Clone

```bash
git clone https://github.com/<org>/<repo>.git
cd <repo>
```

### Run the game

```bash
mvn compile
java -cp target/classes com.ense375.simulator.Main
```

Or, in VS Code, open `Main.java` and click **Run** above `main`.

### How to play

1. Enter your steward's name.
2. Choose a clan (1–5) and a territory (1–3).
3. Each year, choose an action (1–4) and whether to work overtime.
4. Pick a choice for the year's story event.
5. Keep your stats balanced until age 65 to retire. Push unrest too high and you're exiled; run out of resources and you fall.

---

## Testing

Run all tests:

```bash
mvn test
```

Expected: `Tests run: 29, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

| Test file | Techniques | Tests | Passed |
| --- | --- | :---: | :---: |
| `PathAndDataFlowTest.java` | Basis path testing (10 paths), data flow testing | 11 | 11 |
| `IntegrationTest.java` | Integration testing (EventRepository + Controller + Model) | 2 | 2 |
| `BoundaryAndEquivalenceTest.java` | Boundary value analysis, equivalence class testing | 6 | 6 |
| `DecisionTableTest.java` | Decision table testing (DT-Rule 1 – 6) | 6 | 6 |
| `StateAndUseCaseTest.java` | State transition testing (ST-01, ST-02), use case testing (UC-01, UC-02) | 4 | 4 |
| **Total** | | **29** | **29** |

The full test plan (equivalence classes, boundary values, decision rules, state transitions, use cases, paths and du-pairs) is in **[TESTING.md](Testing.md)**.

## Documentation

- **[REPORT.md](Report.md):** problem definition, requirements and constraints, design options, final design, teamwork and project management.
- **[TESTING.md](Testing.md):** test plan and test case details.

---

## Team

| Name | Main responsibilities |
| --- | --- |
| David Tandia James-Nwokocha | `SimulationController`, JSON loader, path/data flow and decision table tests |
| Ikechukwu Ogowuihe | Model classes (`PlayerState`, `Clan`, `Territory`, `LifeStage`), boundary/equivalence and state/use case tests,  TESTING.md |
| Chiemego Nwokolo | `ConsoleMenuView`, `Main`, integration tests, REPORT.md review |

##ProjectVideoLink
[Watch video here] (https://youtu.be/VRA3sjEr63s)

*ENSE 375 – Software Testing and Validation, University of Regina, Fall 2026.*
