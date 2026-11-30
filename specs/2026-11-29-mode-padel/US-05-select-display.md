<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-05 · Select and play padel on the phone

As a player, I want to select padel from the menu and see points, games, and sets during the match.

- Changing modes asks for confirmation. Cancel keeps the match. Confirm starts a match in the selected mode, which remains selected after restart and **RESET**.
- The screen displays advantage, extended tie-break scores, and the final result. Scores remain readable and accessible after a manual **SWAP**. (**AC-5**, **AC-6**, **AC-7**)

## Technical analysis

The menu confirmation comes before calling the controller. The controller replaces the state in one transition, cancels any armed remote reset, and saves the new mode. Rendering reads labels from the engine, keeps B612 for digits, and uses the same ink height for score labels. Games and sets occupy a reserved line above the large digits, separate from the message and controls area.
