# Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
# SPDX-License-Identifier: MIT

Feature: Import a padel mode with a deciding match tie-break

  Background:
    Given the bundled "badminton" mode
    When the player imports the example "padel-super-tie-break"
    And the mode catalog is reopened
    And the player confirms a switch to the imported "padel-super-tie-break" mode

  Scenario: A super tie-break replaces the last set and its match point can be undone
    When the left team wins 6 straight games
    And the right team wins 6 straight games
    Then a match tie-break is in progress
    And the set score is 1 to 1
    And the point labels are "0" to "0"
    When the right team wins 9 rallies
    And the left team wins 10 rallies
    And the current match is saved and restored
    Then a match tie-break is in progress
    And the media title is "STB 10–9 · S1–1"
    When the left team wins 1 rally
    Then the left team has won the match
    And the set score is 2 to 1
    And the media title is "Fin · S2–1"
    When the last rally is undone
    Then a match tie-break is in progress
    And the point labels are "10" to "9"
    And the set score is 1 to 1

  Scenario: The example keeps the ordinary tie-break within a set
    When the right team wins 5 straight games
    And the left team wins 6 straight games
    And the right team wins 1 straight game
    Then a set tie-break is in progress
    When the left team wins 7 rallies
    Then a regular game is in progress
    And the set score is 1 to 0
