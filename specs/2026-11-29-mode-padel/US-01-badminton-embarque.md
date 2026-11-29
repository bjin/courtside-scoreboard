<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# US-01 · Compter en badminton

En tant que joueur de badminton, je veux retrouver le compteur et les commandes habituels pendant que Courtside lit les règles depuis son fichier embarqué.

- Le YAML badminton est la source du plafond à 99, des points numériques et de l’indicateur de service.
- Tactile, commandes média, **UNDO**, **SWAP** et **RESET** gardent leur comportement. Le titre média conserve son format.
- Un test charge une définition avec un autre plafond et vérifie que le même moteur applique ce plafond. (**AC-1**, **AC-5**, **AC-8**)

## Analyse technique

Le service et Compose consomment le même `ScoreState`. On conserve leurs projections numériques et les retours du contrôleur, et on déplace la décision d’accepter un point dans la stratégie. Le replay utilise cette même décision pour valider les anciennes sauvegardes. Les points refusés à la limite ne rejoignent jamais l’historique. Le format des préférences reste celui de l’app précédente jusqu’à US-02.

Le YAML embarqué est chargé au démarrage par un décodeur partagé et typé. Les tests JVM chargent la même ressource que l’APK et en modifient le plafond pour vérifier la délégation.
