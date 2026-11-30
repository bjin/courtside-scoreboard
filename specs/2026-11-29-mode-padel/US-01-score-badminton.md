<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-01 · Score badminton

As a badminton player, I want the familiar scoreboard and controls while Courtside reads the rules from its bundled definition.

- The badminton YAML defines the 99-point cap, numeric points, and serving indicator.
- Touch, media controls, **UNDO**, **SWAP**, and **RESET** keep their behavior. The media title keeps its existing format.
- A test loads a definition with a different cap and verifies that the same engine applies it. (**AC-1**, **AC-5**, **AC-8**)

## Technical analysis

The service and Compose consume the same `ScoreState`. Keep their numeric projections and controller feedback, and move the decision to accept a point into the strategy. Replay uses that same decision to validate old saves. Points rejected at the limit never enter history. Keep the preferences format from the previous app version until US-02.

Load the bundled YAML at startup through a shared, typed decoder. JVM tests load the same resource as the APK and change its cap to verify the delegation.
