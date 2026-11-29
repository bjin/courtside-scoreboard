// Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
// SPDX-License-Identifier: MIT

package io.github.bjin.courtside.core

import org.yaml.snakeyaml.DumperOptions
import org.yaml.snakeyaml.LoaderOptions
import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.constructor.SafeConstructor
import org.yaml.snakeyaml.error.YAMLException
import org.yaml.snakeyaml.representer.Representer

object ModeYaml {
    private val idPattern = Regex("[a-z0-9][a-z0-9-]{0,39}")

    fun decode(source: String): ScoringMode {
        val loader = LoaderOptions().apply {
            isAllowDuplicateKeys = false
            maxAliasesForCollections = 0
            nestingDepthLimit = 12
            codePointLimit = 16_384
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
        require(name != null && name.isNotBlank() && name.length <= 80) { "Invalid mode name" }
        val scoring = root["scoring"].fields("scoring", "game")
        val game = scoring["game"].fields("game", "max_points")
        val cap = game["max_points"] as? Int
        require(cap != null && cap in 1..99) { "max_points must be between 1 and 99" }
        val display = root["display"].fields("display", "media_title", "serve_indicator")
        require(display["media_title"] == listOf("points")) { "Invalid media_title" }
        val indicator = display["serve_indicator"]
        require(indicator == null || indicator == "last_point_winner") { "Invalid serve_indicator" }
        return ScoringMode(id, name, cap, indicator != null, source)
    }

    private fun Any?.fields(label: String, vararg names: String): Map<*, *> {
        require(this is Map<*, *>) { "$label must be a mapping" }
        require(keys.all { it is String && it in names }) { "Unknown field in $label" }
        return this
    }
}
