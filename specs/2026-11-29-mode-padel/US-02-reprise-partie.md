<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-02 · Reprendre une partie

En tant que joueur, je veux retrouver mon score après une mise à jour ou un redémarrage, avec les mêmes règles et la possibilité d’annuler.

- Une sauvegarde existante rouvre en badminton avec ses équipes, ses côtés et son historique.
- Le nouveau format restaure le score à partir de l’historique, des côtés et de la définition conservée avec la partie. Une modification de la définition du catalogue laisse le résultat de la partie sauvegardée intact. (**AC-1**, **AC-10**)

## Analyse technique

Les préférences existantes contiennent `history` et `swapped`. La présence du YAML sauvegardé distingue une partie récente d’une ancienne. On écrit ces trois valeurs dans la même transaction et on relit le score via le même moteur que le jeu en direct. Une sauvegarde ancienne utilise le mode badminton embarqué. Une règle sauvegardée invalide déclenche le même repli qu’un historique corrompu. Le catalogue ne participe pas au replay d’une partie récente.
