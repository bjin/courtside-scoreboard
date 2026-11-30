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
    internal val mediaTitle: List<MediaScoreField>,
    val showLastPointWinner: Boolean,
    internal val sourceYaml: String,
) {
    internal val strategy: ScoringStrategy = RuleBasedScoring(this)
    val tracksSets: Boolean get() = set != null
}

internal enum class MediaScoreField(val yamlName: String) {
    POINTS("points"),
    GAMES("games"),
    SETS("sets"),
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

internal data class TieBreakRules(val atEach: Int, val win: WinRule)
internal data class SetRules(val win: WinRule, val tieBreak: TieBreakRules?)
internal data class MatchRules(val minSets: Int, val decidingTieBreak: TieBreakRules?)

internal data class TeamPoints(val teamA: Int = 0, val teamB: Int = 0) {
    operator fun get(team: Team): Int = when (team) {
        Team.A -> teamA
        Team.B -> teamB
    }

    fun tiedAt(value: Int): Boolean = teamA == value && teamB == value

    fun point(team: Team): TeamPoints = when (team) {
        Team.A -> copy(teamA = teamA + 1)
        Team.B -> copy(teamB = teamB + 1)
    }
}

internal data class MatchScore(
    val points: TeamPoints = TeamPoints(),
    val games: TeamPoints = TeamPoints(),
    val sets: TeamPoints = TeamPoints(),
    val tieBreak: TieBreak? = null,
    val winner: Team? = null,
)

enum class TieBreak {
    SET,
    MATCH,
}

internal interface ScoringStrategy {
    /** An ignored point returns the existing score. */
    fun point(score: MatchScore, team: Team): MatchScore
}

private class RuleBasedScoring(private val mode: ScoringMode) : ScoringStrategy {
    override fun point(score: MatchScore, team: Team): MatchScore {
        if (score.winner != null || mode.game.maxPoints?.let { score.points[team] >= it } == true) return score
        val points = score.points.point(team)
        val activeTieBreak = score.tieBreak
        if (activeTieBreak != null) {
            val rule = checkNotNull(when (activeTieBreak) {
                TieBreak.SET -> mode.set?.tieBreak
                TieBreak.MATCH -> mode.match?.decidingTieBreak
            })
            return if (rule.win.wonBy(points, team)) {
                val games = if (activeTieBreak == TieBreak.SET) score.games.point(team) else score.games
                finishSet(score, games, team)
            } else {
                score.copy(points = points)
            }
        }
        if (mode.game.win?.wonBy(points, team) != true) return score.copy(points = points)

        val games = score.games.point(team)
        val set = checkNotNull(mode.set)
        if (set.win.wonBy(games, team)) return finishSet(score, games, team)
        val tieBreak = set.tieBreak?.takeIf { games.tiedAt(it.atEach) }?.let { TieBreak.SET }
        return score.copy(points = TeamPoints(), games = games, tieBreak = tieBreak)
    }

    private fun finishSet(score: MatchScore, games: TeamPoints, team: Team): MatchScore {
        val sets = score.sets.point(team)
        val match = checkNotNull(mode.match)
        if (sets[team] == match.minSets) return MatchScore(games = games, sets = sets, winner = team)
        val tieBreak = match.decidingTieBreak?.takeIf { sets.tiedAt(it.atEach) }?.let { TieBreak.MATCH }
        return MatchScore(sets = sets, tieBreak = tieBreak)
    }
}
