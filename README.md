# Galaga-style Space Shooter (LibGDX)

A remake of the classic fixed shooter in Java with LibGDX: enemy waves fly in, form up, and dive at the player;
the Boss can capture the player's ship with a tractor beam, and rescuing it gives a dual fighter.
Built for the *Object-Oriented Programming* course at FIIT STU, with the focus on architecture and testing.

- **MVC architecture** with six design patterns: Command, Observer, Strategy, State, Mediator, Factory Method.
- **113 unit tests (JUnit 5 + Mockito), 91% instruction coverage** (JaCoCo, rendering code excluded).
- Enemy AI decisions computed on **background threads** from snapshots, applied safely on the game loop.
- Levels and waves **loaded from a text file**; persistent statistics and high score via serialization.

![Gameplay](docs/gameplay.png)

## Gameplay

- Three enemy types (Bee, Butterfly, Boss) with different health, points and attack behaviour.
- Enemies enter in waves, take their slot in a formation, then break off into dive attacks while firing.
- The Boss's **tractor beam** captures the player's ship; shooting the Boss frees it and the two ships merge into a
  **dual fighter** with double firepower.
- Two projectile types (plasma bolt and an armor-piercing slug), explosions with area damage, critical hits.
- Multiple lives, a HUD with score and lives, menu, settings (sound effects), statistics screen,
  game-over and victory screens.

Controls: **← →** move, **Space** fire, **Ctrl+E** exit.

<img src="docs/game-over.png" alt="Victory and game-over screens" width="600">

## Architecture

| Pattern | Where | What it does |
|---|---|---|
| **Command** | `controller/input` | key presses become `MoveLeftCommand`, `FireCommand`, ...; `InputInvoker` never touches the ship directly |
| **Observer** | `util/events`, managers, renderers | `ScoreManager` publishes `SCORE_CHANGED`, the HUD subscribes; composition via `SubscriptionHandler` instead of inheritance |
| **Strategy** | `model/movement` | `FormationStrategy`, `DiveStrategy`, `BossAttackStrategy`, `ReturnStrategy`, swapped at runtime |
| **State** | `model/entities/state` | the player is `Normal`, `BeingCaptured`, `Captured` or `Dual`; `PlayerShip` delegates movement, firing, damage and collisions to its state |
| **Mediator** | `model/physics/CollisionManager` | entities only report events (`DEAL_DAMAGE`, `PHYSICAL_IMPACT`, ...); the mediator applies the consequences |
| **Factory Method** | `model/factory` | `EntityCreator<T>` with `EnemyCreator` / `EffectCreator`, which instantiate classes by name via reflection, so new enemy or effect types need no factory changes |

Two class hierarchies: `GameEntity → SpaceShip → PlayerShip / EnemyShip → Bee, Butterfly, Boss`, and
`GameEffect → Projectile / AreaEffect → PlasmaBolt, ArmorPiercingSlug, Explosion, TractorBeam`.
A generic `Registry<T>` (on LibGDX's `DelayedRemovalArray`) stores both, so entities can be removed safely during
iteration. Custom exceptions (`LevelLoadException`, `InvalidEntityStateException`) guard level loading and state
changes.

**Concurrency.** Choosing the next diving enemy and the next shooter runs on background threads over a snapshot of the
entity list. Results come back through a `ConcurrentLinkedQueue<Runnable>` and are executed in the main update, so game
state is only ever changed on the game loop; `volatile` flags keep one calculation in flight at a time.

## Levels

`assets/levels.txt` defines levels and waves:

```
LEVEL: 2
1: Butterfly,5; Boss, 5
2: Bee,20; Butterfly,10; Boss, 10
```

## Testing

The test tree mirrors the main code (model, controller, util). Entity tests cover health and state-machine
transitions; physics tests cover hit boxes and the collision mediator; movement, formation and AI tests cover the
strategies and wave spawning; controller tests use Mockito to check that state changes are posted to the render
thread; exception tests force invalid states.

![JaCoCo coverage per package](docs/coverage.png)

## Run

Requires JDK 21+ (the Gradle wrapper downloads everything else).

```bash
./gradlew lwjgl3:run      # play
./gradlew test            # 113 tests, JaCoCo report in core/build/reports/jacoco
```

## Credits

Sprites are from the original Galaga arcade game (© Bandai Namco), used here for a non-commercial student project.
Sound effects were made by me. Built with [LibGDX](https://libgdx.com). Course report (in Slovak): [doc.pdf](doc.pdf).
