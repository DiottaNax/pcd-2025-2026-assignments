# Assignment #01 — Poool Game

## Overview

Design and development of a concurrent version of **`Poool`**, a 2D physics-based board game featuring a large number of bouncing balls (up to thousands), a human-controlled player ball, and an autonomous bot-controlled ball.

The board contains two corner holes at the top. All balls move and bounce against the borders and each other through elastic collisions subject to friction. Both the human player and the bot play asynchronously by applying impulses to their own ball to knock the small balls into the holes.

### Game Rules

- **Scoring:**
  - When a player knocks a small ball into a hole, their score is incremented by `1`.
  - If a small ball knocks another small ball into a hole, scores do not change.
  - Current scores for both the human player and the bot are displayed on the GUI.
- **Controls:**
  - The human player applies instantaneous velocity impulses to their ball asynchronously using the arrow keys (`UP`, `DOWN`, `LEFT`, `RIGHT`).
  - The bot autonomously controls its own ball asynchronously.
- **End Conditions:**
  - All small balls have been pocketed: the player with the highest score wins.
  - A player's ball falls into a hole: the game ends immediately and the other player wins regardless of the current score.

## Assignment Objectives

The project consists of two concurrent implementations of `Poool`:

1. **Multithreaded Version:** Based on explicit Java multithreaded programming using platform threads and high-level synchronization constructs (custom monitors).
2. **Task-Based Version:** Based on a task-oriented approach leveraging the Java **Executor Framework**.

### Report & Verification (`doc/report.pdf`)

Alongside the source code, the assignment includes a technical report covering:
- **Problem Analysis:** Identification of concurrency-relevant aspects, shared state, synchronization needs, and reactivity requirements.
- **Design & Architecture:** Structural organization and behavioral modeling (documented via Petri Nets at an appropriate level of abstraction).
- **Performance Evaluation:** Speedup and scalability benchmarks comparing the concurrent implementations against the sequential baseline across different board configurations (e.g., *minimal*, *large*, *massive*) and core counts.
- **Formal Verification:** Model checking of critical concurrent interactions using **Java PathFinder (JPF)**.

## Project Structure

```text
assignment-1/
├── src/
│   ├── main/java/com/unibo/diottanax/   # Application source code
│   └── test/java/com/unibo/diottanax/   # Unit and concurrency tests
├── doc/                                 # Report (report.pdf)
├── build.gradle.kts                     # Gradle build configuration
└── settings.gradle.kts                  # Gradle settings
```

## Build & Execution

The project uses **Gradle** (with the Gradle Wrapper included).

```bash
# Build the project
./gradlew build

# Run tests
./gradlew test
```

## References

- [Official Assignment #01 Specification (`pslab-unibo/pcd-2025-2026`)](https://github.com/pslab-unibo/pcd-2025-2026/tree/main/assignments/assignment-01)
  - [Sketch 01 — Sequential Physics & Main Loop Notes](https://github.com/pslab-unibo/pcd-2025-2026/blob/main/assignments/assignment-01/sketch-01.md)
  - [Sketch 02 — Asynchronous Input & MVC Notes](https://github.com/pslab-unibo/pcd-2025-2026/blob/main/assignments/assignment-01/sketch-02.md)

## Author

- **Federico Diotallevi** ([@DiottaNax](https://github.com/DiottaNax))
