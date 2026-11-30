# Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
# SPDX-License-Identifier: MIT

Feature: Padel games, sets and match

  Scenario: A game can return to deuce more than once
    Given the bundled "padel" mode
    When the left team wins 1 rally
    Then the point labels are "15" to "0"
    When the left team wins 1 rally
    Then the point labels are "30" to "0"
    When the left team wins 1 rally
    And the right team wins 3 rallies
    Then the point labels are "40" to "40"
    When the left team wins 1 rally
    Then the point labels are "AV" to "40"
    When the right team wins 2 rallies
    Then the point labels are "40" to "AV"
    When the left team wins 1 rally
    Then the point labels are "40" to "40"
    When the left team wins 2 rallies
    Then the game score is 1 to 0
    And the point labels are "0" to "0"
    When the last rally is undone
    Then the game score is 0 to 0
    And the point labels are "AV" to "40"

  Scenario: A set ends with a lead of two games
    Given the bundled "padel" mode
    When the right team wins 4 straight games
    And the left team wins 6 straight games
    Then the set score is 1 to 0
    And the game score is 0 to 0
    When the right team wins 5 straight games
    And the left team wins 6 straight games
    Then the set score is 1 to 0
    And the game score is 6 to 5
    When the left team wins 1 straight game
    Then the set score is 2 to 0
    And the game score is 7 to 5
    And the left team has won the match

  Scenario: A last set decides the match and the match point can be undone
    Given the bundled "padel" mode
    When the left team wins 6 straight games
    And the right team wins 6 straight games
    Then the set score is 1 to 1
    And the game score is 0 to 0
    And the match is still in progress
    When the left team wins 6 straight games
    And the right team wins 1 rally
    Then the set score is 2 to 1
    And the point labels are "0" to "0"
    And the left team has won the match
    When the last rally is undone
    Then the set score is 1 to 1
    And the game score is 5 to 0
    And the point labels are "40" to "0"
    And the match is still in progress
