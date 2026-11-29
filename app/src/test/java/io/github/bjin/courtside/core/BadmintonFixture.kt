// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.core

internal val badmintonYaml: String by lazy {
    checkNotNull(ScoreState::class.java.getResourceAsStream("/badminton.yaml"))
        .bufferedReader().use { it.readText() }
}

internal val badmintonMode: ScoringMode by lazy { ModeYaml.decode(badmintonYaml) }
internal val emptyBadminton: ScoreState by lazy { ScoreState.empty(badmintonMode) }
