<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-07 · Import a YAML mode offline

As a player, I want to import a rules file into Courtside and select the mode without reinstalling the app.

- The Android picker loads a compatible YAML file, the catalog makes the mode selectable, and the local copy remains available after restart.
- A rejected file leaves the match and catalog unchanged. Reimporting a custom mode ID updates the catalog and preserves the rules of the current match. (**AC-9**, **AC-10**)

## Technical analysis

The Android document picker grants temporary access to the selected file. Bounded reading and decoding happen off the main thread. The catalog reserves bundled IDs and only publishes a mode after full validation. A transaction saves the imported YAML, and the catalog replaces the previous definition with the same ID. The match save keeps its own YAML copy, and mode selection confirmation remains the only entry point that replaces the match.
