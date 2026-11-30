# Copyright (c) 2026 Bin Jin <bjin@protonmail.com>
# SPDX-License-Identifier: MIT

# SnakeYAML derives its logger name from TypeDescription::class.java.package.name. R8's default
# package relocation makes Class.getPackage() return null for this code, crashing mode loading.
-keeppackagenames org.yaml.snakeyaml.**
