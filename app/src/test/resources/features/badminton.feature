# Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
# SPDX-License-Identifier: MIT

Feature: Badminton scoring from a mode file

  Scenario: The mode file determines the point cap and serve marker
    Given a badminton mode capped at 2 points with its serve indicator disabled
    When the left team wins 3 rallies
    Then the numeric score is 2 to 0
    And the media title is "2 : 0"
