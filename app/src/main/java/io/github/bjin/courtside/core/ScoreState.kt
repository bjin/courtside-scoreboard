// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.core

/** Display side of the scoreboard, as seen by someone looking at the phone. */
enum class Side {
    LEFT,
    RIGHT,
}

/**
 * The two competitors. Points are recorded per team rather than per display side so that
 * undo keeps reversing the right score after the teams change ends ([ScoreState.swapped]).
 */
enum class Team(val code: Char) {
    A('A'),
    B('B');

    val opponent: Team get() = if (this == A) B else A
}

/**
 * Immutable scoreboard state.
 *
 * The score is a pure function of [history] and [mode]. Points are recorded by team, so changing
 * ends only changes the mapping to display sides.
 */
class ScoreState private constructor(
    val mode: ScoringMode,
    val history: List<Team>,
    private val score: MatchScore,
    /** True when team A is displayed on the right (teams changed ends). */
    val swapped: Boolean,
) {
    val left: Int get() = score.points[teamOn(Side.LEFT)]
    val right: Int get() = score.points[teamOn(Side.RIGHT)]
    val canUndo: Boolean get() = history.isNotEmpty()
    val matchWinner: Side? get() = score.winner?.let(::sideOf)
    val tieBreak: TieBreak? get() = score.tieBreak

    fun scoreOf(side: Side): Int = if (side == Side.LEFT) left else right
    fun pointsLabel(side: Side): String =
        if (tieBreak != null) scoreOf(side).toString() else mode.game.label(score.points, teamOn(side))
    fun gamesOf(side: Side): Int = score.games[teamOn(side)]
    fun setsOf(side: Side): Int = score.sets[teamOn(side)]

    fun teamOn(side: Side): Team = if ((side == Side.LEFT) != swapped) Team.A else Team.B

    /**
     * Display side that won the most recent point, i.e. the side that serves next in badminton
     * (the rally winner serves). Null at 0 : 0, where the first server is chosen by toss.
     */
    val lastPointSide: Side? get() = history.lastOrNull()?.let(::sideOf)

    fun sideOf(team: Team): Side = if (teamOn(Side.LEFT) == team) Side.LEFT else Side.RIGHT

    /** Adds one point to [side] when allowed by the active rules. */
    fun point(side: Side): ScoreState {
        val team = teamOn(side)
        val next = mode.strategy.point(score, team)
        return if (next === score) this else ScoreState(mode, history + team, next, swapped)
    }

    /** Reverses the most recent point; returns `this` when there is nothing to undo. */
    fun undo(): ScoreState {
        if (!canUndo) return this
        val earlier = history.dropLast(1)
        val previous = earlier.fold(MatchScore(), mode.strategy::point)
        return ScoreState(mode, earlier, previous, swapped)
    }

    /** Teams change ends: the scores trade places, history (per team) is kept. */
    fun swapSides(): ScoreState = ScoreState(mode, history, score, !swapped)

    /** Back to 0 : 0 with an empty history. */
    fun reset(): ScoreState = empty(mode)

    /** Compact persistence form: history as a string of team codes, e.g. "AABAB". */
    fun encodeHistory(): String = buildString(history.size) { history.forEach { append(it.code) } }

    override fun equals(other: Any?): Boolean =
        other is ScoreState && other.mode == mode && other.swapped == swapped && other.history == history

    override fun hashCode(): Int = 31 * (31 * mode.hashCode() + history.hashCode()) + swapped.hashCode()

    override fun toString(): String = "ScoreState($left : $right, swapped=$swapped, history=${encodeHistory()})"

    companion object {
        fun empty(mode: ScoringMode): ScoreState = ScoreState(mode, emptyList(), MatchScore(), swapped = false)

        /**
         * Rebuilds a state by replaying [encodedHistory]. Returns null for anything that could not
         * have been produced by [encodeHistory] under these rules.
         */
        fun decode(encodedHistory: String, swapped: Boolean, mode: ScoringMode): ScoreState? {
            val history = ArrayList<Team>(encodedHistory.length)
            var score = MatchScore()
            for (code in encodedHistory) {
                val team = when (code) {
                    Team.A.code -> Team.A
                    Team.B.code -> Team.B
                    else -> return null
                }
                val next = mode.strategy.point(score, team)
                if (next === score) return null
                score = next
                history += team
            }
            return ScoreState(mode, history, score, swapped)
        }
    }
}
