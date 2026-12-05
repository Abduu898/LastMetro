<div align="center">

<img src="src/main/resources/assets/scenes/paris-street-background.png" alt="Pixel art Paris street and métro entrance at dusk" width="100%" />

*Paris scene artwork from the game (not a gameplay screenshot).*

# LAST MÉTRO

### One city. One last train. Keep moving.

A pixel-art arcade runner through a stylized Paris night. Dodge the rush-hour chaos, collect what you can, and reach Châtelet before the last métro leaves.

[Gameplay](#gameplay) · [Getting Started](#getting-started) · [Controls](#controls) · [Architecture](#architecture) · [Documentation](#documentation)

![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-5382A1?style=for-the-badge&logo=java&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Epitech Project](https://img.shields.io/badge/Epitech-2D%20Game-6C63FF?style=for-the-badge)

</div>

> **Project:** Epitech MSc Pro — 2D Game

> **Genre:** 2D endless runner · **Language:** Java · **Window:** 1280 × 720 (scales with the window)

---

## The last train is waiting

The streets are almost empty, the metro entrance is ahead, and the clock is running down. In **Catch the Last Métro**, make it 500 metres to the platform before the 50-second countdown ends. Prefer a longer challenge? **Endless Commute** carries the run underground and steadily raises the pace while you chase your saved best distance.

The game is built around short, readable decisions: jump a ground obstacle, slide under an overhead one, and decide whether a pickup is worth the risk.

## At a glance

| Catch the Last Métro | Endless Commute |
| --- | --- |
| Reach the platform at 500 m before time runs out. | Keep going and beat your best distance. |
| Start with three hearts; medals reflect time and hits. | Continue underground as the route gets faster. |
| A successful arrival triggers the train boarding sequence. | High score is saved between sessions. |

### Route

```mermaid
flowchart LR
    A[Paris streets<br/>0–225 m] -->|Transfer| B[Metro approach<br/>225–375 m]
    B -->|Transfer| C[Underground platform<br/>375–500 m]
    C -->|Catch mode: board train| D[Results]
    C -. Endless mode continues .-> C
```

## Gameplay

- **Jump** over barriers and other ground hazards. Releasing jump early gives a shorter hop; a brief input buffer lets a jump begin just as you land.
- **Slide** under overhead hazards. Holding slide in the air speeds up your fall.
- **Protect your three hearts.** A collision costs one heart and gives a short period of invulnerability. A heart pickup restores health, or awards points when health is already full.
- **Build a coin streak.** Coins are worth 25 points; every seven coins raises the multiplier, up to 4×. The streak fades after a short gap and breaks on a hit.
- **Use a Navigo card.** It awards points and attracts nearby coins for a limited time.
- **Watch the route change.** Each section has its own obstacle patterns. A transfer briefly pauses the simulation while the next scene fades in.

## Controls

| Action | Key |
| --- | :---: |
| Jump | `Space` |
| Slide / fast-fall | `↓` |
| Pause / resume | `P` or `Esc` |
| Toggle sound | `F8` |
| Toggle reduced motion | `F9` |
| Catch the Last Métro | `1` |
| Endless Commute | `2` |
| Help | `H` |
| Controls & Settings | `O` |
| Retry | `R` |

Jump and slide can be rebound in **Controls & Settings**. Menus and results screens also accept mouse input. The game pauses when its window loses focus.

## Getting started

### Requirements

- **JDK 21**
- **Apache Maven 3.9+**
- A desktop environment that can display JavaFX windows

### Run the game

From the repository root, start the JavaFX application with Maven:

```bash
mvn javafx:run
```

> `javafx:run` is a Maven goal, so include `mvn`. `nvm` is a Node.js version manager and is not used by this Java project.

In IntelliJ IDEA, open the folder containing `pom.xml`, allow Maven to load the project, then run the Maven goal `javafx:run` from the Maven tool window.

### Run checks and generate API docs

```bash
mvn verify
```

This runs the automated test suite, checks the configured coverage thresholds for the game model, and generates the Java API documentation at `target/reports/apidocs/index.html`.

### Windows packaged build

With JDK 21 and Maven available, run this from PowerShell:

```powershell
./scripts/package-windows.ps1
```

The self-contained application image is written to `target/dist/LastMetro/`. It includes a Windows launcher and a bundled Java runtime.

## Architecture

The project keeps the simulation rules separate from JavaFX presentation. `MainApp` wires the application together, advances the simulation at a fixed 60 updates per second, routes input, and asks the view to render. The `model` owns gameplay state and rules; presentation code observes game events without becoming the source of those rules.

```mermaid
flowchart TB
    Player[Keyboard / Mouse] --> App[MainApp<br/>JavaFX lifecycle & input]
    App --> Clock[FixedStepAccumulator<br/>60 Hz simulation]
    Clock --> World[GameWorld<br/>gameplay state & rules]
    World --> Patterns[Route pattern selection]
    World --> Strategies[Hazard movement strategies]
    World --> Observer[GameObserver events]
    Observer --> View[GameRenderer & UI]
    App --> View
    View --> Screen[JavaFX Canvas / Stage]
    App --> Audio[GameAudio]
    World --> Persistence[High score & settings]
```

### Source map

```text
src/
├── main/
│   ├── java/com/lastmetro/
│   │   ├── MainApp.java          JavaFX entry point and application wiring
│   │   ├── animation/            Fixed-step timing and visual transitions
│   │   ├── audio/                Sound playback
│   │   ├── feedback/             Screen feedback effects
│   │   ├── model/                Simulation, player, hazards, pickups, rules
│   │   ├── patterns/             State, factory, and observer patterns
│   │   ├── persistence/          Saved settings and high score
│   │   ├── strategy/             Hazard movement behavior
│   │   └── view/                 Rendering, menus, HUD, and screens
│   └── resources/assets/         Sprites, backgrounds, pixel font, and audio
└── test/java/                    Automated tests

docs/                             Game design and UML diagrams
scripts/                          Packaging and asset utilities
```

## Design notes

A few patterns are used where they keep game behavior easier to extend and explain:

- **State** — player states such as running, jumping, and sliding encapsulate state-specific behavior.
- **Factory** — route pattern creation centralizes the choice and construction of obstacle sequences.
- **Observer** — model events are communicated to presentation code through `GameObserver`.
- **Strategy** — hazards can use different movement behaviors behind a common contract.

These patterns support separation of concerns: simulation, rendering, movement behavior, and saved preferences each have distinct responsibilities.

## Saved data and accessibility

The Endless Commute record and the player's control, sound, and reduced-motion preferences are stored in the user's home directory, outside the project checkout. Sound and reduced motion can be toggled with `F8` and `F9`, or changed in **Controls & Settings**. Reduced motion limits screen shake, flashes, and animated effects.

## Documentation

- [Game Design Document](docs/GDD.md) — modes, controls, route, hazards, pickups, and scoring.
- [UML class diagram](docs/uml.puml) — major classes, relationships, and pattern roles.
- [Runtime sequence diagram](docs/sequence.puml) — how input, simulation, rendering, and audio interact during a frame.
- [Pixel route asset notes](docs/PIXEL_ROUTE_ART.json) — source material and route asset details.

The `.puml` diagrams are PlantUML source files; open them with a PlantUML viewer or extension to render them.

## Asset utilities

Most players do not need these scripts. To regenerate bundled audio:

```bash
python scripts/generate-audio.py
```

Other art and voice preparation tools are in `scripts/`, with notes in `docs/`. Original artwork is kept under `raw_assets/`.

## About this project

Last Métro was developed as an Epitech school project. The codebase, artwork, and supporting documentation are organized for review and demonstration. For the most accurate gameplay and project requirements, consult the source and the linked design documents.
