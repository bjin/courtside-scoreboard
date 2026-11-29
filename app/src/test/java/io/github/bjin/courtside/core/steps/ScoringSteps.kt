// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.core.steps

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import io.github.bjin.courtside.core.ModeYaml
import io.github.bjin.courtside.core.ScoreState
import io.github.bjin.courtside.core.Side
import io.github.bjin.courtside.core.badmintonYaml
import io.github.bjin.courtside.core.watchTitle
import org.junit.Assert.assertEquals

class ScoringSteps {
    private lateinit var state: ScoreState

    @Given("a badminton mode capped at {int} points with its serve indicator disabled")
    fun customBadminton(cap: Int) {
        val source = badmintonYaml
            .replace("max_points: 99", "max_points: $cap")
            .replace("  serve_indicator: last_point_winner", "")
        state = ScoreState.empty(ModeYaml.decode(source))
    }

    @When("the left team wins {int} rallies")
    fun leftRallies(count: Int) {
        repeat(count) { state = state.point(Side.LEFT) }
    }

    @Then("the numeric score is {int} to {int}")
    fun numericScore(left: Int, right: Int) {
        assertEquals(left, state.left)
        assertEquals(right, state.right)
    }

    @Then("the media title is {string}")
    fun mediaTitle(expected: String) {
        assertEquals(expected, watchTitle(state, markServer = true))
    }
}
