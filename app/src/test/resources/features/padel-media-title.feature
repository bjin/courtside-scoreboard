# Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
# SPDX-License-Identifier: MIT

Feature: The padel score in media metadata

  Scenario: The title places points first and follows the physical sides
    Given the bundled "padel" mode
    When the left team wins 6 straight games
    And the left team wins 4 straight games
    And the right team wins 3 straight games
    And the left team wins 3 rallies
    And the right team wins 2 rallies
    Then the media title is "40–30 · J4–3 · S1–0"
    When the right team wins 1 rally
    And the left team wins 1 rally
    Then the media title is "AV–40 · J4–3 · S1–0"
    When the player swaps sides
    Then the media title is "40–AV · J3–4 · S0–1"

  Scenario: A tie-break title gives numeric points and the final title gives sets
    Given the bundled "padel" mode
    When the left team wins 6 straight games
    And the right team wins 5 straight games
    And the left team wins 6 straight games
    And the right team wins 1 straight game
    And the right team wins 5 rallies
    And the left team wins 6 rallies
    Then the media title is "TB 6–5 · S1–0"
    When the left team wins 1 rally
    Then the media title is "Fin · S2–0"
