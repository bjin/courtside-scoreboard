<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-03 · Compter les jeux et les sets de padel

En tant que joueur de padel, je veux que chaque point fasse avancer automatiquement le jeu, le set et le match.

- Le moteur lit le YAML padel pour compter 0, 15, 30, 40 et l’avantage classique, y compris les retours répétés à égalité.
- Les tests couvrent les jeux gagnés, les sets à 6–4 et 7–5, le troisième set à 1–1 ainsi que la fin de match et son annulation. (**AC-2**, **AC-3**, **AC-4**, **AC-8**)

## Analyse technique

La même stratégie applique les seuils du jeu, du set et du match et produit un score immuable par équipe. Le libellé reste distinct du nombre de points gagnés. Ainsi un jeu peut revenir à égalité plusieurs fois et le replay reconstitue l’avantage et les transitions. La partie terminée conserve les jeux du dernier set et ignore les nouveaux échanges jusqu’à une annulation ou un reset. Les commandes continuent de passer par le contrôleur.
