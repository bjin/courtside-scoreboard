// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.core

import org.yaml.snakeyaml.DumperOptions
import org.yaml.snakeyaml.LoaderOptions
import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.constructor.SafeConstructor
import org.yaml.snakeyaml.error.YAMLException
import org.yaml.snakeyaml.representer.Representer
import java.io.Reader

object ModeYaml {
    private const val MAX_SOURCE_CHARS = 16_384
    private val idPattern = Regex("[a-z0-9][a-z0-9-]{0,39}")

    fun decode(reader: Reader): ScoringMode {
        val buffer = CharArray(MAX_SOURCE_CHARS + 1)
        var count = 0
        while (count < buffer.size) {
            val read = reader.read(buffer, count, buffer.size - count)
            if (read == -1) break
            count += read
        }
        return decode(String(buffer, 0, count))
    }

    fun decode(source: String): ScoringMode {
        require(source.length <= MAX_SOURCE_CHARS) { "Mode YAML is too large" }
        val loader = LoaderOptions().apply {
            isAllowDuplicateKeys = false
            maxAliasesForCollections = 0
            nestingDepthLimit = 12
            codePointLimit = MAX_SOURCE_CHARS
        }
        val dumper = DumperOptions()
        val yaml = Yaml(SafeConstructor(loader), Representer(dumper), dumper, loader)
        val document = try {
            yaml.load<Any?>(source)
        } catch (badYaml: YAMLException) {
            throw IllegalArgumentException("Invalid mode YAML", badYaml)
        }
        val root = document.fields("mode", "schema_version", "id", "name", "scoring", "display")
        require(root["schema_version"] == 1) { "Unsupported schema_version" }
        val id = root["id"] as? String
        require(id != null && idPattern.matches(id)) { "Invalid mode id" }
        val name = root["name"] as? String
        require(name != null && name.isNotBlank() && name.length <= 80 && name.none { it.isISOControl() }) {
            "Invalid mode name"
        }
        val scoring = root["scoring"].fields("scoring", "game", "set", "match")
        val game = gameRules(scoring["game"])
        val set = scoring["set"]?.let(::setRules)
        val match = scoring["match"]?.let(::matchRules)
        require((game.win != null) == (set != null) && (set != null) == (match != null)) {
            "Game, set and match win rules must be declared together"
        }
        val display = root["display"].fields("display", "media_title", "serve_indicator")
        val titleFields = mediaTitle(display["media_title"], tracksSets = set != null)
        val indicator = display["serve_indicator"]
        require(indicator == null || (set == null && indicator == "last_point_winner")) { "Invalid serve_indicator" }
        return ScoringMode(id, name, game, set, match, titleFields, indicator != null, source)
    }

    private fun mediaTitle(value: Any?, tracksSets: Boolean): List<MediaScoreField> {
        require(value is List<*> && value.size in 1..3) { "Invalid media_title" }
        val fields = value.map { entry ->
            requireNotNull(MediaScoreField.entries.find { it.yamlName == entry }) { "Unknown media_title field" }
        }
        require(fields.first() == MediaScoreField.POINTS && fields.distinct().size == fields.size) {
            "media_title must start with points and its fields must be unique"
        }
        require(tracksSets || fields.size == 1) { "media_title requires game and set scoring" }
        return fields
    }

    private fun gameRules(value: Any?): GameRules {
        val game = value.fields("game", "max_points", "point_labels", "advantage_label", "win")
        val cap = if ("max_points" in game) game.number("max_points", 1..99) else null
        val win = game["win"]?.let { winRule(it, "min_points") }
        require((cap == null) != (win == null)) { "Declare either max_points or a game win rule" }

        val labels = if ("point_labels" in game) {
            val raw = game["point_labels"] as? List<*>
            require(win != null && raw != null && raw.size == win.minimum) { "Invalid point_labels" }
            raw.map { it.scoreLabel() }
        } else {
            emptyList()
        }
        val advantage = game["advantage_label"]?.scoreLabel()
        require(labels.isEmpty() == (advantage == null) && (advantage == null || win?.margin == 2)) {
            "Point labels require an advantage label and a margin of two"
        }
        return GameRules(cap, labels, advantage, win)
    }

    private fun setRules(value: Any?): SetRules {
        val set = value.fields("set", "win", "tie_break")
        val win = winRule(set["win"], "min_games")
        val tieBreak = set["tie_break"]?.fields("tie_break", "at_games_each", "win")?.let {
            TieBreakRules(it.number("at_games_each", maxOf(1, win.minimum - 1)..99), winRule(it["win"], "min_points"))
        }
        return SetRules(win, tieBreak)
    }

    private fun matchRules(value: Any?): MatchRules {
        val match = value.fields("match", "win", "deciding_tie_break")
        val minSets = match["win"].fields("match win", "min_sets").number("min_sets", 1..9)
        val decidingTieBreak = match["deciding_tie_break"]?.fields("deciding_tie_break", "at_sets_each", "win")?.let {
            val at = it.number("at_sets_each", 1 until minSets)
            require(at == minSets - 1) { "The deciding tie-break must replace the final set" }
            TieBreakRules(at, winRule(it["win"], "min_points"))
        }
        return MatchRules(minSets, decidingTieBreak)
    }

    private fun winRule(value: Any?, threshold: String): WinRule {
        val rule = value.fields("win", threshold, "margin")
        return WinRule(rule.number(threshold, 1..99), rule.number("margin", 1..99))
    }

    private fun Map<*, *>.number(key: String, range: IntRange): Int {
        val value = this[key] as? Int
        require(value != null && value in range) { "$key must be in $range" }
        return value
    }

    private fun Any?.scoreLabel(): String {
        require(this is String && isNotBlank() && length <= 8 && none { it.isISOControl() }) { "Invalid score label" }
        return this
    }

    private fun Any?.fields(label: String, vararg names: String): Map<*, *> {
        require(this is Map<*, *>) { "$label must be a mapping" }
        require(keys.all { it is String && it in names }) { "Unknown field in $label" }
        return this
    }
}
