# Last Métro — Game Design Document

## Concept

Last Métro is a pixel-art arcade runner set in Paris at 1:14 AM. The commuter is
trying to reach the last train before it leaves from Châtelet.

The game has two modes:

- **Catch the Last Métro:** cover 500 metres before a 50-second countdown ends.
  The player starts with three hearts. Reaching the platform starts an automatic
  boarding and train-departure sequence.
- **Endless Commute:** survive for distance and beat the saved high score. The
  route continues underground and scroll speed increases with distance.

## Player and controls

The commuter stays near the left side of the screen while the route scrolls.
Space jumps over ground hazards. Releasing early makes a shorter jump. Jump
input buffers briefly before landing. Down slides beneath overhead hazards and
fast-falls when held during a jump; a jump can cancel a slide.

A hit costs one heart and briefly makes the player invulnerable. The collision
edge is slightly forgiving so a small visual graze does not always count as a
hit. The run ends on a zero-heart loss, timeout in Catch the Last Métro, or the
train leaving during the finish sequence.

## Hazards, patterns, and pickups

The route factory chooses from stage-specific obstacle patterns and avoids
immediate repeats when drawing at random; a hit-triggered recovery can override
that choice. Patterns include road barriers,
crates, e-scooters, dog waste, pigeons, overhead signs, paired obstacles, and
recovery sections. Ground obstacles are cleared with a jump; pigeons and signs
are avoided with a slide.

Gold coins appear in low trails and jump arcs. A coin is worth 25 points. Every
seven coins raises the multiplier, up to 4×; the streak expires after 2.8 seconds
and a hit breaks it. Navigo cards award 100 points and attract nearby coins for
five seconds. Red hearts restore one life up to three; a heart collected at full
health awards 50 points. A hit advances the next recovery opportunity.

Clean dodges, pickups collected just after landing, and hit-free route sections
award additional points. Catching the train awards 500 points. A successful
Catch the Last Métro run receives bronze, silver, or gold according to its
remaining time and hit count.

## Route and pacing

The route has three sections: Paris streets (0–225 m), the metro approach
(225–375 m), and the underground platform (375–500 m). Transfers pause the
countdown and simulation while the destination scene fades in. The first
transfer lasts 2.4 seconds; retries in the same session use 0.9 seconds. Endless
mode continues on the underground platform after 500 m.

The simulation advances at a fixed 60 Hz. In Endless Commute, the scroll speed
ramps with distance and reaches 2.5 times its starting pace.

## Implementation overview

- `model` contains the game state and simulation without JavaFX rendering.
- `view` renders the player, route, hazards, pickups, menus, and results.
- `patterns.state` models running, jumping, and sliding player states.
- `strategy` gives hazards their movement behavior.
- `patterns.factory.HazardFactory` selects route patterns.
- `patterns.observer.GameObserver` passes game events to presentation code.
- `persistence` stores settings and the Endless high score.

Sound and reduced-motion preferences can be changed in Controls & Settings or
toggled with F8 and F9. Both preferences are saved between runs.
