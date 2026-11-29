// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.core.steps

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import io.github.bjin.courtside.core.ModeYaml
import io.github.bjin.courtside.core.Cancellable
import io.github.bjin.courtside.core.DelayedRunner
import io.github.bjin.courtside.core.MediaTitleLabels
import io.github.bjin.courtside.core.ScoreSnapshot
import io.github.bjin.courtside.core.ScoreState
import io.github.bjin.courtside.core.ScoreStore
import io.github.bjin.courtside.core.ScoreboardController
import io.github.bjin.courtside.core.Side
import io.github.bjin.courtside.core.TieBreak
import io.github.bjin.courtside.core.badmintonMode
import io.github.bjin.courtside.core.badmintonYaml
import io.github.bjin.courtside.core.bundledModeYaml
import io.github.bjin.courtside.core.watchTitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull

class ScoringSteps {
    private lateinit var state: ScoreState
    private lateinit var snapshot: ScoreSnapshot

    @Given("a badminton mode capped at {int} points with its serve indicator disabled")
    fun customBadminton(cap: Int) {
        val source = badmintonYaml
            .replace("max_points: 99", "max_points: $cap")
            .replace("  serve_indicator: last_point_winner", "")
        state = ScoreState.empty(ModeYaml.decode(source))
    }

    @Given("the bundled {string} mode")
    fun bundledMode(id: String) {
        state = ScoreState.empty(ModeYaml.decode(bundledModeYaml(id)))
    }

    @When("the player confirms a switch to the bundled {string} mode")
    fun confirmMode(id: String) {
        val controller = ScoreboardController(
            store = object : ScoreStore {
                override fun load() = this@ScoringSteps.state
                override fun save(state: ScoreState) {
                    this@ScoringSteps.state = state
                }
            },
            uptimeMillis = { 0L },
            wallTimeMillis = { 0L },
            delayed = DelayedRunner { _, _ -> Cancellable {} },
        )
        controller.selectMode(ModeYaml.decode(bundledModeYaml(id)))
    }

    @When("the scoreboard is reset")
    fun reset() {
        state = state.reset()
    }

    @Then("the active mode is {string}")
    fun activeMode(id: String) {
        assertEquals(id, state.mode.id)
    }

    @When("the player swaps sides")
    fun swap() {
        state = state.swapSides()
    }

    @When("the left team wins {int} rally/rallies")
    fun leftRallies(count: Int) {
        repeat(count) { state = state.point(Side.LEFT) }
    }

    @When("the right team wins {int} rally/rallies")
    fun rightRallies(count: Int) {
        repeat(count) { state = state.point(Side.RIGHT) }
    }

    @When("the left team wins {int} straight game/games")
    fun leftGames(count: Int) = leftRallies(count * 4)

    @When("the right team wins {int} straight game/games")
    fun rightGames(count: Int) = rightRallies(count * 4)

    @Then("the point labels are {string} to {string}")
    fun pointLabels(left: String, right: String) {
        assertEquals(left, state.pointsLabel(Side.LEFT))
        assertEquals(right, state.pointsLabel(Side.RIGHT))
    }

    @Then("the game score is {int} to {int}")
    fun gameScore(left: Int, right: Int) {
        assertEquals(left, state.gamesOf(Side.LEFT))
        assertEquals(right, state.gamesOf(Side.RIGHT))
    }

    @Then("the set score is {int} to {int}")
    fun setScore(left: Int, right: Int) {
        assertEquals(left, state.setsOf(Side.LEFT))
        assertEquals(right, state.setsOf(Side.RIGHT))
    }

    @Then("the left team has won the match")
    fun leftWon() {
        assertEquals(Side.LEFT, state.matchWinner)
    }

    @Then("the match is still in progress")
    fun matchInProgress() {
        assertNull(state.matchWinner)
    }

    @Then("a set tie-break is in progress")
    fun setTieBreak() {
        assertEquals(TieBreak.SET, state.tieBreak)
    }

    @Then("a regular game is in progress")
    fun regularGame() {
        assertNull(state.tieBreak)
        assertNull(state.matchWinner)
    }

    @Given("a legacy badminton save with history {string} and sides swapped")
    fun legacyScore(history: String) {
        snapshot = ScoreSnapshot(history, swapped = true, modeYaml = null)
    }

    @When("the saved match is restored")
    fun restore() {
        state = snapshot.restore(badmintonMode)
    }

    @When("the current match is saved and restored")
    fun restoreCurrent() {
        state = ScoreSnapshot.from(state).restore(badmintonMode)
    }

    @When("the current match is saved and restored with a catalog cap of {int}")
    fun restoreWithUpdatedCatalog(cap: Int) {
        val updated = ModeYaml.decode(badmintonYaml.replace("max_points: 99", "max_points: $cap"))
        state = ScoreSnapshot.from(state).restore(updated)
    }

    @When("the last rally is undone")
    fun undo() {
        state = state.undo()
    }

    @Then("the numeric score is {int} to {int}")
    fun numericScore(left: Int, right: Int) {
        assertEquals(left, state.left)
        assertEquals(right, state.right)
    }

    @Then("the media title is {string}")
    fun mediaTitle(expected: String) {
        assertEquals(expected, watchTitle(state, markServer = true, labels = MediaTitleLabels("J", "S", "Fin")))
    }
}
