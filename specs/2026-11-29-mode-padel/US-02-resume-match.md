<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-02 · Resume a match

As a player, I want to recover my score after an update or restart, with the same rules and the ability to undo.

- An existing save reopens in badminton with its teams, sides, and history.
- The new format restores the score from history, sides, and the definition saved with the match. Updating the catalog definition leaves a saved match unchanged. (**AC-1**, **AC-10**)

## Technical analysis

The existing preferences contain `history` and `swapped`. The presence of saved YAML distinguishes a recent match from an older one. Write all three values in the same transaction and replay the score through the same engine used for live play. An older save uses the bundled badminton mode. An invalid saved rule falls back in the same way as corrupted history. The catalog is not involved when replaying a recent match.
