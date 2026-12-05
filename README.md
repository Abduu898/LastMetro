# Last Métro

A pixel-art arcade runner set in Paris. Reach Châtelet before the last train departs, or see how far you can travel in an endless run.

## Game modes

### Catch the Last Métro

Travel 500 metres before the 50-second countdown reaches zero. You begin with three hearts. Reach the platform in time to board the train. Your medal depends on your remaining time and whether you took damage.

### Endless Commute

Keep running for as long as you can and beat your saved high score. The route continues underground and gradually gets faster.

## How to play

Avoid ground hazards by jumping. Slide beneath overhead hazards. You can shorten a jump by releasing the jump key early, and holding slide while airborne makes you descend faster. A hit costs one heart; the run ends when you lose all your hearts.

Collect items as you run:

- **Metro coins** add to your score. Every seven coins increases the score multiplier, up to 4×. The coin streak expires if you wait too long.
- **Navigo cards** award points and attract nearby coins for a short time.
- **Heart pickups** restore one heart, up to the three-heart limit. At full health, a heart pickup awards points instead.

The route moves through three sections: Paris streets, the metro approach, and the underground platform. Transfers between sections briefly pause the run.

## Controls

| Action | Key |
| --- | --- |
| Jump | Space |
| Slide / fast-fall | Down |
| Pause / resume | P or Esc |
| Toggle sound | F8 |
| Toggle reduced motion | F9 |
| Open Catch the Last Métro | 1 |
| Open Endless Commute | 2 |
| Open help | H |
| Open settings | O |
| Retry | R |

Jump and slide can be rebound in **Controls & Settings**. Menus and results screens also accept mouse input. The game pauses when its window loses focus.

## Requirements

- JDK 21
- Apache Maven 3.9 or later
- A desktop environment capable of running JavaFX

## Run from source

Clone the repository, open a terminal in the project directory, and start the game:

~~~bash
mvn javafx:run
~~~

To run tests, enforce gameplay coverage, and generate the API documentation:

~~~bash
mvn verify
~~~

The game opens at a 1280 × 720 logical resolution and scales with the window. Generated Java API documentation is written to target/reports/apidocs/.

## Build a Windows application

On Windows, with JDK 21 and Maven installed, run:

~~~powershell
./scripts/package-windows.ps1
~~~

The packaged application is created under target/dist/LastMetro/. It includes a Windows launcher and a bundled Java runtime, so players do not need to install Java separately.

## Project layout

~~~text
src/main/java/com/lastmetro/
├── MainApp.java       Application entry point and input handling
├── model/             Game simulation and rules
├── view/              Rendering and interface
├── animation/         Animation and transitions
├── patterns/          State, factory, and observer implementations
├── strategy/          Hazard movement behavior
├── persistence/       High scores and player settings
└── audio/             Sound playback

src/main/resources/    Sprites, backgrounds, fonts, and audio
src/test/java/         Automated tests
docs/                  Game design and asset documentation
scripts/               Packaging and asset tools
~~~

## Player data

The Endless Commute high score and control, sound, and reduced-motion preferences are saved in the user's home directory. They are kept between runs and are separate from the project files.

## Accessibility

Sound and reduced motion can be toggled with **F8** and **F9**, or changed in **Controls & Settings**. Reduced motion limits screen shake, flashes, and animated effects. These preferences are saved between runs.

## Asset tools

Most players do not need the asset tools. To regenerate the bundled audio, run:

~~~bash
python scripts/generate-audio.py
~~~

The Windows voice-generation script and pixel-art route preparation script are documented alongside their source files in scripts/ and docs/. Raw source artwork is kept under raw_assets/.

## Project documentation

- [Game design document](docs/GDD.md) — game modes, controls, and gameplay rules.
- [Class diagram](docs/uml.puml) — the main classes and how responsibilities are separated.
- [Runtime sequence diagram](docs/sequence.puml) — how input, simulation, rendering, and audio work together.
