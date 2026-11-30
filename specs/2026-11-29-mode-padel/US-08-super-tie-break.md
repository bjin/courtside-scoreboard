<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-08 · Play a deciding super tie-break

As a padel player, I want to play an imported variant where a super tie-break replaces the third set.

- An importable example file starts the deciding tie-break at 1–1. It keeps the ordinary set tie-break at 6–6 and serves as an end-to-end test of the configurable engine.
- At 10–9, the match continues. At 11–9, the result is 2–1 in sets. The screen and media title identify the deciding phase, and **UNDO** reopens it. (**AC-7**, **AC-11**)

## Technical analysis

The deciding tie-break is a match rule distinct from the set tie-break. The tied score threshold must leave exactly one set for each team to win. The engine then opens a numeric phase, and winning the tie-break awards a deciding set. The example file is shared by the documentation and Gherkin test. Replay runs through the same transitions for saves and undo.

## Validation

The example was imported offline on Android 17. The screen and MediaSession show the super tie-break at 10–9 and then the 2–1 result. After restart, the match restores 10–9. After the match ends, **UNDO** reopens that score. The Gradle suite and Gherkin scenarios pass.
