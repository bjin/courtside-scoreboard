<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-07 · Importer un mode YAML hors ligne

En tant que joueur, je veux importer un fichier de règles dans Courtside et sélectionner le mode sans réinstaller l’application.

- Le sélecteur Android charge un YAML compatible, le catalogue le rend sélectionnable et la copie locale reste utilisable après redémarrage.
- Un fichier rejeté laisse la partie et le catalogue intacts. Réimporter l’identifiant d’un mode personnalisé actualise le catalogue et conserve les règles de la partie en cours. (**AC-9**, **AC-10**)

## Analyse technique

Le sélecteur de documents Android donne un accès ponctuel au fichier choisi. La lecture et le décodage bornés se font hors du thread principal. Le catalogue réserve les identifiants embarqués et ne publie un mode qu’après validation complète. Une transaction enregistre le YAML importé et le catalogue remplace la définition précédente par identifiant. La sauvegarde du match conserve sa propre copie du YAML et la confirmation de sélection reste le seul point d’entrée qui remplace la partie.
