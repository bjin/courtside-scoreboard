# Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
# SPDX-License-Identifier: MIT

Feature: Resume a saved match

  Scenario: A save from before scoring modes retains its sides and undo history
    Given a legacy badminton save with history "AAB" and sides swapped
    When the saved match is restored
    Then the numeric score is 1 to 2
    When the last rally is undone
    Then the numeric score is 0 to 2

  Scenario: A resumed match keeps the rules it started with
    Given a badminton mode capped at 2 points with its serve indicator disabled
    When the left team wins 2 rallies
    And the current match is saved and restored with a catalog cap of 5
    And the last rally is undone
    And the left team wins 3 rallies
    Then the numeric score is 2 to 0
    And the media title is "2 : 0"
