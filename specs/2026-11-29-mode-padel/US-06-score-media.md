<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-06 · Suivre le score via les commandes média

En tant que joueur qui utilise une montre ou une télécommande média, je veux consulter le score de padel et corriger une erreur depuis le terrain.

- Les commandes média existantes permettent d’ajouter un point, d’annuler et de déclencher le reset protégé dans le mode actif.
- Les titres publiés mettent les points en premier et couvrent le jeu en cours, l’avantage, le tie-break et la fin de match. Le test vérifie aussi le changement d’ordre après **SWAP**. (**AC-5**, **AC-7**)

## Analyse technique

Le formateur utilise les libellés et les compteurs de `ScoreState`, déjà ordonnés selon les côtés physiques. Les segments du YAML sont validés, leurs préfixes courts suivent la langue de l’app et le badminton conserve son titre historique. La session formate au moment de publier afin qu’une mise à jour en attente utilise la langue courante. Les tests JVM vérifient les titres exacts. Le test instrumenté utilise les commandes et les champs de la vraie `MediaSession`.
