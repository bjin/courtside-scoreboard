<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-08 · Jouer un super tie-break décisif

En tant que joueur de padel, je veux jouer une variante importée où un super tie-break remplace le troisième set.

- Un fichier d’exemple importable déclenche le jeu décisif à 1–1. Il conserve le tie-break de set ordinaire à 6–6 et sert de test de bout en bout du moteur configurable.
- À 10–9, le match continue. À 11–9, le résultat est 2–1 en sets. L’écran et le titre média identifient la phase décisive et **UNDO** la rouvre. (**AC-7**, **AC-11**)

## Analyse technique

Le jeu décisif est une règle du match distincte du tie-break de set. Le seuil d’égalité doit laisser à chaque équipe exactement un set à gagner. Le moteur ouvre alors une phase numérique et la victoire au tie-break ajoute un set décisif. Le fichier d’exemple est partagé entre la documentation et le test Gherkin. Le replay traverse les mêmes transitions pour la sauvegarde et l’annulation.

## Validation

L’exemple a été importé hors ligne sur Android 17. L’écran et la MediaSession indiquent le super tie-break à 10–9 puis le résultat 2–1. Après redémarrage, la partie retrouve 10–9. Après la fin du match, **UNDO** rouvre ce score. La suite Gradle et les scénarios Gherkin passent.
