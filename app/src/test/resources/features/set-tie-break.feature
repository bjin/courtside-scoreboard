# Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
# SPDX-License-Identifier: MIT

Feature: Padel set tie-break

  Background:
    Given the bundled "padel" mode
    When the right team wins 5 straight games
    And the left team wins 6 straight games
    And the right team wins 1 straight game

  Scenario: A tie-break opens at six games apiece and can be undone
    Then a set tie-break is in progress
    And the game score is 6 to 6
    And the point labels are "0" to "0"
    When the last rally is undone
    Then a regular game is in progress
    And the game score is 6 to 5
    And the point labels are "0" to "40"

  Scenario: A resumed tie-break needs a two-point lead
    When the right team wins 6 rallies
    And the left team wins 7 rallies
    And the current match is saved and restored
    Then a set tie-break is in progress
    And the point labels are "7" to "6"

    When the left team wins 1 rally
    Then a regular game is in progress
    And the set score is 1 to 0
    And the point labels are "0" to "0"
    When the last rally is undone
    Then a set tie-break is in progress
    And the set score is 0 to 0
    And the point labels are "7" to "6"

  Scenario: Extended tie-breaks keep three-digit scores
    When the teams split 99 pairs of rallies
    And the left team wins 1 rally
    Then a set tie-break is in progress
    And the point labels are "100" to "99"
    And the media title is "TB 100–99 · S0–0"
