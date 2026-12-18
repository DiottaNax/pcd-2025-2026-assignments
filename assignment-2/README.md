# Assignment #02 — FSStat

## Overview

**`FSStatLib`**, is a library providing an asynchronous method `getFSReport`, together with example programs showcasing its usage.

Given a root directory `D`, a maximum file size `MaxFS`, and a number of size bands `NB`, `getFSReport(D, MaxFS, NB)` asynchronously explores `D` (recursively including all subdirectories) and computes a report containing:

- **Total File Count:** the total number of files belonging to `D` (including all subdirectories, recursively).
- **File Size Distribution:** given a file size MaxFS and a number of file size bands NB dividing the file size range [0, MaxFS], the method computes for each band the number of files with a size included in it and the number of files with a size bigger that MaxFS (so complexively NB + 1 size ranges).

## Assignment Objectives

The library and its example program are developed in three distinct versions, each designed strictly around the programming discipline characterizing its concurrency paradigm (avoiding forced code reuse or shared abstractions that would undermine any individual approach):

1. **Event-Loop Version:** based on non-blocking asynchronous programming with event loops (using Vert.x).
2. **Reactive Version:** based on reactive streams and asynchronous dataflows using RxJava.
3. **Virtual Threads Version:** based on lightweight concurrency using Java **Virtual Threads**.

## Project Structure

```text
assignment-2/
├── src/
│   ├── main/java/com/unibo/diottanax/   # Library implementations and example programs
│   └── test/java/com/unibo/diottanax/   # Unit and concurrency tests
├── doc/                                 # Report (report.pdf)
├── build.gradle.kts                     # Gradle build configuration
└── settings.gradle.kts                  # Gradle settings
```

