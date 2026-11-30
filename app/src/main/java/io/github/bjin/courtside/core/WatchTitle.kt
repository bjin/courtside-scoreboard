// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.core

/**
 * Marks the serving side in the watch title. U+25CF and [NO_SERVE_MARK] (U+25CB) are part of the
 * common CJK character sets (GB 2312, JIS X 0208, KS X 1001), so watch fonts that cover CJK text
 * include both, at the same width.
 */
const val SERVE_MARK = "●"

/** Fills the other end of the watch title, so the centred score doesn't shift when the serve moves. */
const val NO_SERVE_MARK = "○"

data class MediaTitleLabels(val games: String = "G", val sets: String = "S", val finished: String = "Final")

/**
 * The score as the watch shows it (the session's track title), e.g. "11 : 9". With [markServer],
 * [SERVE_MARK] sits beside the score of the side that won the last point and serves next, and
 * [NO_SERVE_MARK] at the other end: "● 11 : 9 ○" or "○ 11 : 9 ●", and "○ 0 : 0 ○" before the first
 * rally. The spaces keep a circle from reading as a digit ("1○" looks like "10").
 */
fun watchTitle(score: ScoreState, markServer: Boolean, labels: MediaTitleLabels = MediaTitleLabels()): String {
    if (score.mode.tracksSets) return matchTitle(score, labels)
    val title = "${score.left} : ${score.right}"
    if (!markServer || !score.mode.showLastPointWinner) return title
    val server = score.lastPointSide
    val left = if (server == Side.LEFT) SERVE_MARK else NO_SERVE_MARK
    val right = if (server == Side.RIGHT) SERVE_MARK else NO_SERVE_MARK
    return "$left $title $right"
}

private fun matchTitle(score: ScoreState, labels: MediaTitleLabels): String {
    val sets = "${labels.sets}${score.setsOf(Side.LEFT)}–${score.setsOf(Side.RIGHT)}"
    if (score.matchWinner != null) return "${labels.finished} · $sets"

    val points = "${score.pointsLabel(Side.LEFT)}–${score.pointsLabel(Side.RIGHT)}"
    val current = when (score.tieBreak) {
        TieBreak.SET -> "TB $points"
        TieBreak.MATCH -> "STB $points"
        null -> points
    }
    return score.mode.mediaTitle.mapNotNull { field ->
        when (field) {
            MediaScoreField.POINTS -> current
            MediaScoreField.GAMES -> if (score.tieBreak == null) {
                "${labels.games}${score.gamesOf(Side.LEFT)}–${score.gamesOf(Side.RIGHT)}"
            } else {
                null
            }
            MediaScoreField.SETS -> sets
        }
    }.joinToString(" · ")
}
