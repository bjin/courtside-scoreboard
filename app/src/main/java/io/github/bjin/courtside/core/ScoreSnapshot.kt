// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.core

internal data class ScoreSnapshot(
    val history: String,
    val swapped: Boolean,
    /** Absent in older saves, which always used the built-in badminton rules. */
    val modeYaml: String?,
) {
    fun restore(badminton: ScoringMode): ScoreState {
        val mode = try {
            modeYaml?.let(ModeYaml::decode) ?: badminton
        } catch (_: IllegalArgumentException) {
            return ScoreState.empty(badminton)
        }
        return ScoreState.decode(history, swapped, mode) ?: ScoreState.empty(mode)
    }

    companion object {
        fun from(state: ScoreState) = ScoreSnapshot(state.encodeHistory(), state.swapped, state.mode.sourceYaml)
    }
}
