<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-04 · Jouer un tie-break de set

En tant que joueur de padel, je veux jouer le tie-break automatiquement à 6–6 en jeux pour départager le set.

- À 6–6 en jeux, les points du tie-break commencent à 0–0. À 7–6 en points, le tie-break continue. À 8–6, il termine le set à 7–6 en jeux.
- **UNDO** revient de part et d’autre de l’entrée et de la sortie du tie-break. Le score d’un tie-break en cours est restauré après redémarrage. (**AC-3**, **AC-4**)

## Analyse technique

Le passage à égalité au seuil de jeux du YAML ouvre une phase de tie-break à 0–0. Elle utilise les points numériques et sa propre condition de victoire. La fin du tie-break attribue le dernier jeu et le set dans la même transition. Le replay réexécute ces transitions, ce qui permet de restaurer le score, les libellés et le set précédent après **UNDO**.
