<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-03 · Score padel games and sets

As a padel player, I want each point to advance the game, set, and match automatically.

- The engine reads the padel YAML to score 0, 15, 30, 40, and classic advantage, including repeated returns to deuce.
- Tests cover games won, sets at 6–4 and 7–5, a deciding third set at 1–1, and match completion and undo. (**AC-2**, **AC-3**, **AC-4**, **AC-8**)

## Technical analysis

The same strategy applies the game, set, and match thresholds and produces an immutable score for each team. Labels remain distinct from the number of points won. A game can therefore return to deuce repeatedly, and replay reconstructs advantage and transitions. A completed match keeps the final set's games and ignores new rallies until undo or reset. Commands continue to pass through the controller.
