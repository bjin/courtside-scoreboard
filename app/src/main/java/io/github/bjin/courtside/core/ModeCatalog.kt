// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.core

internal class ModeCatalog(
    private val bundled: List<ScoringMode>,
    private val imported: Map<String, ScoringMode> = emptyMap(),
) {
    val modes: List<ScoringMode> = bundled + imported.values.sortedBy { it.name }

    fun including(mode: ScoringMode): ModeCatalog {
        require(bundled.none { it.id == mode.id }) { "Reserved mode id: ${mode.id}" }
        return ModeCatalog(bundled, imported + (mode.id to mode))
    }

    fun restored(sources: Map<String, *>): ModeCatalog = sources.entries.fold(this) { catalog, (id, value) ->
        try {
            val mode = (value as? String)?.let(ModeYaml::decode)
            if (mode?.id == id) catalog.including(mode) else catalog
        } catch (_: IllegalArgumentException) {
            catalog
        }
    }
}
