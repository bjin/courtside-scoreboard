// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.core

internal fun bundledModeYaml(id: String): String =
    checkNotNull(ScoreState::class.java.getResourceAsStream("/$id.yaml"))
        .bufferedReader().use { it.readText() }

internal val badmintonYaml: String by lazy { bundledModeYaml("badminton") }
internal val badmintonMode: ScoringMode by lazy { ModeYaml.decode(badmintonYaml) }
internal val emptyBadminton: ScoreState by lazy { ScoreState.empty(badmintonMode) }
internal val badmintonCap: Int get() = requireNotNull(badmintonMode.game.maxPoints)
