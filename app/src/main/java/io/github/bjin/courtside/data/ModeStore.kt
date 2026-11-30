// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.data

import android.content.Context
import androidx.core.content.edit
import io.github.bjin.courtside.core.ModeCatalog
import io.github.bjin.courtside.core.ScoringMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The catalog is separate from the rules snapshot attached to the current match. */
class ModeStore(context: Context, bundled: List<ScoringMode>) {
    private val prefs = context.getSharedPreferences("scoring_modes", Context.MODE_PRIVATE)
    private var catalog = ModeCatalog(bundled).restored(prefs.all)
    private val _modes = MutableStateFlow(catalog.modes)
    val modes = _modes.asStateFlow()

    /** Main thread only. [mode] has already been decoded and validated. */
    fun importMode(mode: ScoringMode) {
        val updated = catalog.including(mode)
        prefs.edit { putString(mode.id, mode.sourceYaml) }
        catalog = updated
        _modes.value = updated.modes
    }
}
