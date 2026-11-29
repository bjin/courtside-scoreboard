<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-05 · Choisir et jouer en padel sur le téléphone

En tant que joueur, je veux sélectionner le padel dans le menu et lire les points, jeux et sets pendant le match.

- Le changement de mode demande confirmation. Annuler conserve la partie. Confirmer démarre une partie dans le mode choisi, conservé après redémarrage et **RESET**.
- L’écran affiche l’avantage, le tie-break prolongé et le résultat final. Les scores restent lisibles et accessibles après un **SWAP** manuel. (**AC-5**, **AC-6**, **AC-7**)

## Analyse technique

La confirmation du menu précède l’appel au contrôleur. Le contrôleur remplace l’état en une seule transition, annule un reset distant éventuellement armé et sauvegarde le nouveau mode. Le rendu lit les libellés du moteur, garde B612 pour les chiffres et utilise la même hauteur d’encre pour les libellés du score. Les jeux et sets occupent une ligne réservée au-dessus des grands chiffres, distincte de la zone des messages et des contrôles.
