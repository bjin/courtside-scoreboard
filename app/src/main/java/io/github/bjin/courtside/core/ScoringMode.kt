// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.core

@ConsistentCopyVisibility
data class ScoringMode internal constructor(
    val id: String,
    val name: String,
    val maxPoints: Int,
    val showLastPointWinner: Boolean,
    internal val sourceYaml: String,
) {
    internal val strategy: ScoringStrategy = RuleBasedScoring(this)
}

internal data class TeamPoints(val teamA: Int = 0, val teamB: Int = 0) {
    operator fun get(team: Team): Int = when (team) {
        Team.A -> teamA
        Team.B -> teamB
    }

    fun point(team: Team): TeamPoints = when (team) {
        Team.A -> copy(teamA = teamA + 1)
        Team.B -> copy(teamB = teamB + 1)
    }
}

internal interface ScoringStrategy {
    /** An ignored point returns the existing score. */
    fun point(score: TeamPoints, team: Team): TeamPoints
}

private class RuleBasedScoring(private val mode: ScoringMode) : ScoringStrategy {
    override fun point(score: TeamPoints, team: Team): TeamPoints =
        if (score[team] >= mode.maxPoints) score else score.point(team)
}
