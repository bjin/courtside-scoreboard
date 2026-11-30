<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-06 · Follow the score through media controls

As a player using a watch or media remote, I want to check the padel score and correct a mistake from the court.

- Existing media controls can add a point, undo, and trigger the protected reset in the active mode.
- Published titles put points first and cover the current game, advantage, tie-break, and match end. The test also checks the order change after **SWAP**. (**AC-5**, **AC-7**)

## Technical analysis

The formatter uses `ScoreState` labels and counters, already ordered by physical side. YAML segments are validated, their short prefixes follow the app language, and badminton keeps its historical title. The session formats at publish time so a pending update uses the current language. JVM tests check exact titles. The instrumentation test uses commands and fields from the real `MediaSession`.
