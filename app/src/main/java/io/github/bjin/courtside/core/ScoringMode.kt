// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.core

@ConsistentCopyVisibility
data class ScoringMode internal constructor(
    val id: String,
    val name: String,
    internal val game: GameRules,
    internal val set: SetRules?,
    internal val match: MatchRules?,
    val showLastPointWinner: Boolean,
    internal val sourceYaml: String,
) {
    internal val strategy: ScoringStrategy = RuleBasedScoring(this)
    val tracksSets: Boolean get() = set != null
}

internal data class GameRules(
    val maxPoints: Int?,
    val pointLabels: List<String>,
    val advantageLabel: String?,
    val win: WinRule?,
) {
    fun label(points: TeamPoints, team: Team): String {
        val value = points[team]
        if (pointLabels.isEmpty()) return value.toString()
        return pointLabels.getOrNull(value)
            ?: advantageLabel?.takeIf { value > points[team.opponent] }
            ?: pointLabels.last()
    }
}

internal data class WinRule(val minimum: Int, val margin: Int) {
    fun wonBy(score: TeamPoints, team: Team): Boolean =
        score[team] >= minimum && score[team] - score[team.opponent] >= margin
}

internal data class SetRules(val win: WinRule)
internal data class MatchRules(val minSets: Int)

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

internal data class MatchScore(
    val points: TeamPoints = TeamPoints(),
    val games: TeamPoints = TeamPoints(),
    val sets: TeamPoints = TeamPoints(),
    val winner: Team? = null,
)

internal interface ScoringStrategy {
    /** An ignored point returns the existing score. */
    fun point(score: MatchScore, team: Team): MatchScore
}

private class RuleBasedScoring(private val mode: ScoringMode) : ScoringStrategy {
    override fun point(score: MatchScore, team: Team): MatchScore {
        if (score.winner != null || mode.game.maxPoints?.let { score.points[team] >= it } == true) return score
        val points = score.points.point(team)
        if (mode.game.win?.wonBy(points, team) != true) return score.copy(points = points)

        val games = score.games.point(team)
        if (mode.set?.win?.wonBy(games, team) != true) return score.copy(points = TeamPoints(), games = games)

        val sets = score.sets.point(team)
        return if (sets[team] == mode.match?.minSets) {
            MatchScore(games = games, sets = sets, winner = team)
        } else {
            MatchScore(sets = sets)
        }
    }
}
