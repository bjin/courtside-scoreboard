# Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
# SPDX-License-Identifier: MIT

Feature: Import rules for a scoring mode

  Scenario: An imported mode appears in the catalog and can be selected later
    Given the bundled "badminton" mode
    When the left team wins 5 rallies
    And the player imports a mode with ID "short-count" and a cap of 2 points
    And the mode catalog is reopened
    Then the mode catalog lists "short-count"
    And the active mode is "badminton"
    And the numeric score is 5 to 0
    When the player confirms a switch to the imported "short-count" mode
    And the left team wins 3 rallies
    Then the active mode is "short-count"
    And the numeric score is 2 to 0

  Scenario: Reimporting a mode changes new matches and preserves a saved match
    Given the bundled "badminton" mode
    When the player imports a mode with ID "short-count" and a cap of 2 points
    And the player confirms a switch to the imported "short-count" mode
    And the left team wins 2 rallies
    And the player imports a mode with ID "short-count" and a cap of 5 points
    And the mode catalog is reopened
    And the current match is saved and restored
    And the last rally is undone
    And the left team wins 4 rallies
    Then the active mode is "short-count"
    And the numeric score is 2 to 0
    When the player confirms a switch to the imported "short-count" mode
    And the left team wins 4 rallies
    Then the numeric score is 4 to 0

  Scenario: An import cannot replace a built-in mode
    Given the bundled "badminton" mode
    When the left team wins 3 rallies
    And the player imports a mode with ID "badminton" and a cap of 2 points
    Then the mode import is rejected and the catalog still contains only built-in modes
    And the numeric score is 3 to 0

  Scenario: A malformed file leaves the score and catalog intact
    Given the bundled "badminton" mode
    When the left team wins 3 rallies
    And the player imports these rules:
      """
      schema_version: [
      """
    Then the mode import is rejected and the catalog still contains only built-in modes
    And the numeric score is 3 to 0
