# Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
# SPDX-License-Identifier: MIT

Feature: Select a scoring mode

  Scenario: Confirming a new mode starts a new match and saves that mode
    Given the bundled "badminton" mode
    When the left team wins 8 rallies
    And the player confirms a switch to the bundled "padel" mode
    Then the point labels are "0" to "0"
    When the left team wins 1 rally
    And the current match is saved and restored
    Then the active mode is "padel"
    And the point labels are "15" to "0"
    When the scoreboard is reset
    Then the active mode is "padel"
    And the point labels are "0" to "0"
