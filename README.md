# Chrono Shift — Java 2D Game

A 2D grid-based game where your past moves come back to haunt you as ghosts.

## Project Structure

```
src/chronoshift/
├── Main.java                         Entry point
├── core/
│   ├── GameWindow.java               JFrame setup
│   ├── GamePanel.java                Main game loop, input, state
│   ├── GameConstants.java            All tunable values
│   ├── GameState.java                MENU / PLAYING / PAUSED / GAME_OVER
│   ├── Camera.java                   Smooth lerp camera, world↔screen coords
│   └── World.java                    Tilemap (50×38) generation and rendering
├── entities/
│   ├── Player.java                   Explorer character, pixel sprite, movement
│   ├── Ghost.java                    Robot ghost, trail, AI hook
│   ├── Orb.java                      Collectible score orb (+5)
│   ├── DangerZone.java               Red X kill tile
│   └── PowerUp.java                  Shield / Freeze / Boost
├── ai/
│   └── GhostAI.java                  Replay / Hunter / Predictor strategies
├── rendering/
│   ├── HUD.java                      Score bar, power-up timers, messages
│   └── Minimap.java                  Top-right world overview
├── sound/
│   └── SoundManager.java             Procedural WAV SFX (pure Java)
└── util/
    ├── Direction.java                 UP/DOWN/LEFT/RIGHT enum
    └── ParticleSystem.java            Burst particle effects
```

## How to Compile & Run

### Using javac directly

```bash
# From project root
find src -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out chronoshift.Main
```

### Using an IDE

- IntelliJ IDEA / Eclipse: Import as a Java project, set `src` as source root, run `chronoshift.Main`.

## Controls

| Key               | Action              |
| ----------------- | ------------------- |
| Arrow keys / WASD | Move                |
| R                 | Restart (game over) |
| P                 | Pause / Resume      |
| M                 | Mute / Unmute       |

## Game Features

- **Camera system** — smooth lerp camera following the player across a 50×38 world
- **Minimap** — top-right corner shows full world, your trail, ghosts, orbs, viewport
- **3 Ghost AI modes** — Replay (follows your exact path), Hunter (chases you), Predictor (anticipates your next move)
- **Power-ups** — Shield (absorbs 1 hit), Freeze (stops ghosts 5s), Speed Boost (6s)
- **Particle effects** — burst on orb collect, power-up pickup, death, shield block
- **Pixel-art sprites** — Explorer player, Robot ghost, procedurally drawn with Graphics2D
- **Procedural SFX** — all sound effects generated in pure Java (no audio files needed)

## No-Sound Version

The `chrono_shift_no_sound` build contains a stub `SoundManager.java` where
all methods are empty no-ops. The rest of the code is identical.
To switch between versions, simply swap the `SoundManager.java` file in
`src/chronoshift/sound/`.

## Requirements

- Java 17 or later (uses switch expressions)
- No external libraries required
