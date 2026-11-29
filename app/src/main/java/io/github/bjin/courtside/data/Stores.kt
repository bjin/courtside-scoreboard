// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.data

import android.content.Context
import androidx.core.content.edit
import io.github.bjin.courtside.core.ScoreSnapshot
import io.github.bjin.courtside.core.ScoreState
import io.github.bjin.courtside.core.ScoreStore
import io.github.bjin.courtside.core.ScoringMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists the history (the score is replayed from it). `apply()` updates the in-memory map at once
 * and writes the file on a background thread, so a change never delays the next frame; Android
 * flushes pending writes when the activity stops or the service finishes a command.
 */
class PrefsScoreStore(context: Context, private val badminton: ScoringMode) : ScoreStore {
    private val prefs = context.getSharedPreferences("score", Context.MODE_PRIVATE)

    override fun load(): ScoreState = ScoreSnapshot(
        history = prefs.getString(KEY_HISTORY, "").orEmpty(),
        swapped = prefs.getBoolean(KEY_SWAPPED, false),
        modeYaml = prefs.getString(KEY_MODE_YAML, null),
    ).restore(badminton)

    override fun save(state: ScoreState) {
        val snapshot = ScoreSnapshot.from(state)
        prefs.edit {
            putString(KEY_HISTORY, snapshot.history)
            putBoolean(KEY_SWAPPED, snapshot.swapped)
            putString(KEY_MODE_YAML, snapshot.modeYaml)
        }
    }

    private companion object {
        const val KEY_HISTORY = "history"
        const val KEY_SWAPPED = "swapped"
        const val KEY_MODE_YAML = "mode_yaml"
    }
}

data class Settings(
    val darkTheme: Boolean = true,
    val keepScreenOn: Boolean = true,
    val maxBrightness: Boolean = true,
    val showOnLockScreen: Boolean = true,
    val haptics: Boolean = true,
    /** Tint the half that won the last point: in badminton the rally winner serves next. */
    val highlightServer: Boolean = true,
    /** Expose remote (session-only) volume so watch volume presses arm/confirm a reset. */
    val volumeReset: Boolean = true,
    /**
     * Also treat changes of the phone's real media volume as reset presses and put the volume
     * back at once: for watch apps that set the phone volume directly instead of the session's.
     * Off by default: the COROS app sends volume to the session, so this is not needed for it.
     */
    val phoneVolumeFallback: Boolean = false,
    /** Play a short inaudible clip so media keys (headsets, BT remotes) are routed to this app. */
    val claimMediaButtons: Boolean = true,
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    fun update(transform: (Settings) -> Settings) {
        val updated = transform(_settings.value)
        if (updated == _settings.value) return
        _settings.value = updated
        prefs.edit {
            putBoolean(DARK, updated.darkTheme)
            putBoolean(KEEP_ON, updated.keepScreenOn)
            putBoolean(BRIGHT, updated.maxBrightness)
            putBoolean(LOCK, updated.showOnLockScreen)
            putBoolean(HAPTICS, updated.haptics)
            putBoolean(HIGHLIGHT_SERVER, updated.highlightServer)
            putBoolean(VOLUME_RESET, updated.volumeReset)
            putBoolean(PHONE_VOLUME, updated.phoneVolumeFallback)
            putBoolean(CLAIM_KEYS, updated.claimMediaButtons)
        }
    }

    private fun read(): Settings {
        val d = Settings()
        return Settings(
            darkTheme = prefs.getBoolean(DARK, d.darkTheme),
            keepScreenOn = prefs.getBoolean(KEEP_ON, d.keepScreenOn),
            maxBrightness = prefs.getBoolean(BRIGHT, d.maxBrightness),
            showOnLockScreen = prefs.getBoolean(LOCK, d.showOnLockScreen),
            haptics = prefs.getBoolean(HAPTICS, d.haptics),
            highlightServer = prefs.getBoolean(HIGHLIGHT_SERVER, d.highlightServer),
            volumeReset = prefs.getBoolean(VOLUME_RESET, d.volumeReset),
            phoneVolumeFallback = prefs.getBoolean(PHONE_VOLUME, d.phoneVolumeFallback),
            claimMediaButtons = prefs.getBoolean(CLAIM_KEYS, d.claimMediaButtons),
        )
    }

    private companion object {
        const val DARK = "dark_theme"
        const val KEEP_ON = "keep_screen_on"
        const val BRIGHT = "max_brightness"
        const val LOCK = "show_on_lock_screen"
        const val HAPTICS = "haptics"
        const val HIGHLIGHT_SERVER = "highlight_server"
        const val VOLUME_RESET = "volume_reset"
        const val PHONE_VOLUME = "phone_volume_fallback"
        const val CLAIM_KEYS = "claim_media_buttons"
    }
}
