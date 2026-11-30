<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-04 · Play a set tie-break

As a padel player, I want a tie-break to start automatically at 6–6 in games to decide the set.

- At 6–6 in games, tie-break points start at 0–0. The tie-break continues at 7–6 in points. At 8–6, it ends the set at 7–6 in games.
- **UNDO** works on both sides of entering and leaving the tie-break. An in-progress tie-break score is restored after a restart. (**AC-3**, **AC-4**)

## Technical analysis

Reaching the games threshold in the YAML opens a tie-break phase at 0–0. It uses numeric points and its own win condition. The end of the tie-break awards the final game and the set in the same transition. Replay reruns these transitions, allowing the score, labels, and previous set to be restored with **UNDO**.
