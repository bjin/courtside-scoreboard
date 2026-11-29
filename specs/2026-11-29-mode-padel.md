<!-- Copyright (c) 2026 Bin Jin <bjin@protonmail.com> -->
<!-- SPDX-License-Identifier: MIT -->

# Spec: Modes de comptage YAML et padel

## 1. Meta

- Date de rédaction · 29 novembre 2026
- Statut · Implémentée et vérifiée

## 2. Contexte / Problème

Courtside compte actuellement chaque échange comme un point de badminton et projette un entier par côté. Le padel demande des transitions automatiques entre points, jeux, sets et fin de match. Une fois le moteur livré, un joueur doit pouvoir ajouter un mode de comptage compatible en important un fichier, sans recompiler l’application.

## 3. Objectifs

- Jouer un match de padel en deux sets gagnants avec avantage classique et tie-break à 6–6 dans chaque set.
- Embarquer les modes badminton et padel sous forme de fichiers YAML et interpréter leurs règles avec une stratégie de comptage commune dans `core/`.
- Importer un mode compatible hors ligne et le sélectionner depuis le menu. Le changement de mode demande confirmation avant d’effacer la partie précédente.
- Vérifier que le même moteur prend en charge une variante importée avec super tie-break à un set partout.

## 4. Non-objectifs

- Golden Point, Star Point, éditeur intégré et exécution de scripts ou de plugins.
- Suivi de l’ordre de service et changement automatique de côté.
- Historique de matchs, profils, synchronisation ou intégration spécifique à une montre.

## 5. Scope

**In**

- Jeu ordinaire à 0, 15, 30, 40 puis jeu si l’écart le permet. À 40–40, le point suivant donne l’avantage. Un point de l’équipe adverse ramène à 40–40 et un point de l’équipe à l’avantage termine le jeu.
- Un set se gagne à 6 jeux avec deux jeux d’écart, à 7–5 ou à 7–6 après tie-break. À 6–6, le tableau affiche les points du tie-break à partir de 0–0. Le tie-break se gagne à partir de 7 points avec deux points d’écart.
- Après le premier set gagné par une équipe, le set suivant démarre automatiquement si le match continue. Après le deuxième set gagné par la même équipe, le tableau affiche le résultat et garde **UNDO** et **RESET** utilisables. Un point supplémentaire laisse le résultat intact.
- Le format YAML couvre les points numériques plafonnés, les libellés de points et d’avantage, les seuils et marges de victoire, le tie-break de set et le tie-break décisif de match. Le profil padel embarqué joue un troisième set normal à 1–1. Un profil importé peut le remplacer par un super tie-break en 10 points minimum, avec deux points d’écart. Le tie-break de set reste à 7 points minimum dans cette variante.
- Le padel affiche le score courant, les jeux et les sets. Le titre média place les points en premier, par exemple `40–30 · J4–3 · S1–0`, `AV–40 · J4–3 · S1–0`, `TB 6–5 · S1–0` ou `Fin · S2–1`. Le super tie-break peut s’afficher `STB 10–9 · S1–1`. Chaque paire respecte les côtés physiques. Le changement de côté se fait avec **SWAP**.
- Le menu propose **Importer un mode**. Android donne accès au fichier choisi et Courtside conserve une copie privée après validation. L’import ajoute ou actualise le mode dans le catalogue. Le joueur choisit ensuite le mode dans le menu.

Règles de référence pour le comptage et le format du match · [Fédération internationale de padel, règle 1](https://www.padelfip.com/wp-content/uploads/2025/12/FIP_Rules-of-Padel-1.pdf#page=10).

**Out**

- Nouveaux raccourcis distants, suivi du serveur en padel et catalogue en ligne.

## 6. Risques et Impacts

- Une sauvegarde antérieure doit rouvrir en badminton avec le même score, les mêmes côtés et un historique encore annulable. La sauvegarde reste locale et le diagnostic des commandes distantes reste accessible dans le menu.
- Le changement de mode efface le score et l’historique après confirmation. Annuler la confirmation conserve la partie et le mode courant. Revenir plus tard au mode précédent ouvre une nouvelle partie.
- Une partie sauvegarde l’historique et une copie des règles utilisées. Réimporter une définition ou supprimer son fichier d’origine laisse le score en cours et son annulation intacts. Une nouvelle partie sélectionnée avec la définition actualisée utilise les nouvelles règles.
- Un fichier illisible, incompatible ou incohérent produit une erreur dans le menu. Le catalogue et la partie restent intacts. Les identifiants des modes embarqués sont réservés.
- Le rendu actuel suppose des nombres de deux chiffres. En padel, il doit aussi afficher l’avantage et un tie-break prolongé, avec une échelle commune aux deux côtés et une représentation accessible.
- La teinte de service du badminton correspond au gagnant du dernier point. En padel, le tableau et le titre média omettent l’indicateur de service.

## 7. Approche proposée

Le contrôleur conserve l’association des côtés aux équipes, les protections des entrées, la publication de l’état et la sauvegarde. Une stratégie Kotlin commune interprète une définition de mode typée et calcule le score à partir des points gagnés par équipe. L’écran et la session média utilisent les mêmes données de score. Android s’occupe du choix et du stockage des fichiers.

Les modes embarqués passent par le même décodage et la même validation que les imports. Le schéma versionné décrit des règles de comptage connues, avec des champs et des valeurs vérifiables. Les variantes qui combinent ces règles sont ajoutables par fichier. Une mécanique supplémentaire exige une extension du moteur et du schéma. Les détails du schéma sont affinés lors de l’analyse des cartes.

Le journal des points permet à **UNDO** de revenir avant un point décisif, même si ce point a terminé un jeu, déclenché ou terminé un tie-break, remporté un set ou terminé le match. **SWAP** conserve son effet après **UNDO**. **RESET** vide l’historique du mode courant après confirmation par les gestes déjà prévus.

## 8. Alternatives considérées

- Des stratégies Kotlin distinctes conviennent à des modes livrés avec l’application. Chaque nouveau mode coderait ses propres règles et demanderait un nouveau build.
- Conserver deux parties en parallèle permettrait de reprendre chaque sport. Le flux retenu propose une confirmation avant de démarrer une nouvelle partie dans le mode choisi.

## 9. Incréments et cartes

| Incrément | Valeur livrée | Cartes dans l’ordre |
| --- | --- | --- |
| 1 · Badminton sur le moteur commun | Le compteur existant fonctionne depuis une définition embarquée et les parties sauvegardées restent reprenables. | [US-01 Compter en badminton](2026-11-29-mode-padel/US-01-badminton-embarque.md), [US-02 Reprendre une partie](2026-11-29-mode-padel/US-02-reprise-partie.md) |
| 2 · Padel jouable | Un match complet est jouable sur le téléphone et avec les commandes média. | [US-03 Compter jeux et sets](2026-11-29-mode-padel/US-03-jeux-sets-padel.md), [US-04 Jouer un tie-break](2026-11-29-mode-padel/US-04-tie-break.md), [US-05 Choisir et jouer en padel](2026-11-29-mode-padel/US-05-selection-affichage.md), [US-06 Suivre le score via média](2026-11-29-mode-padel/US-06-score-media.md) |
| 3 · Modes importables | Un joueur ajoute un mode compatible hors ligne et joue la variante super tie-break depuis un fichier. | [US-07 Importer un mode](2026-11-29-mode-padel/US-07-import-yaml.md), [US-08 Jouer un super tie-break](2026-11-29-mode-padel/US-08-super-tie-break.md) |

## 10. Plan de test

- Tests JVM des transitions, de l’annulation par équipe, du plafond badminton et des protections de reset.
- Tests de décodage et de validation, de sauvegarde et de relecture des anciens scores et des parties en tie-break, y compris après réimport.
- Build Android à chaque incrément. Sur émulateur ou appareil disponible, vérifier les parcours livrés, notamment le choix du mode, les commandes média et l’import depuis le sélecteur de fichiers. Consigner les essais sur montre effectivement réalisés.

## 11. Critères d’acceptation

- **AC-1** · Une sauvegarde badminton existante conserve score, côtés et annulation. Le plafond reste à 99.
- **AC-2** · En padel, le score suit 0 → 15 → 30 → 40. À 40–40, les équipes peuvent revenir à égalité autant de fois que nécessaire. L’équipe à l’avantage gagne le jeu si elle gagne le point suivant.
- **AC-3** · Un set se termine à 6–4 ou 7–5. À 6–6 en jeux, le tie-break démarre à 0–0. À 7–6 en points il continue et à 8–6 le set se termine à 7–6 en jeux.
- **AC-4** · Après deux sets gagnés par la même équipe, les points supplémentaires sont ignorés. **UNDO** rétablit l’état exact d’avant le point décisif, y compris aux frontières jeu, set, tie-break et match.
- **AC-5** · **SWAP** est manuel. Un point tactile ou média va à l’équipe du côté visé et **UNDO** suit cette équipe après un **SWAP**. Les protections de reset restent actives.
- **AC-6** · Le menu permet de changer de mode après confirmation. Un refus conserve la partie. Après confirmation et redémarrage, l’app retrouve le mode choisi et la partie de ce mode. **RESET** conserve le mode actif.
- **AC-7** · Les points, jeux et sets sont lisibles à l’écran, y compris l’avantage, un tie-break à trois chiffres et le résultat final. Le titre média contient les segments convenus pour le jeu, l’avantage, le tie-break et la fin de match, dans l’ordre physique des côtés.
- **AC-8** · Les fichiers YAML embarqués déclarent les règles badminton et padel. Une modification compatible des seuils ou libellés dans un fichier de test change le résultat attendu avec le même moteur.
- **AC-9** · Un YAML compatible au nouvel identifiant devient sélectionnable après import hors ligne, sans réinstallation. Un fichier invalide ou un identifiant embarqué produit une erreur et laisse la partie et le catalogue intacts.
- **AC-10** · Après réimport d’un identifiant personnalisé, une partie en cours reprend et s’annule selon sa définition initiale, même après redémarrage. Une nouvelle sélection de la définition mise à jour utilise les nouvelles règles.
- **AC-11** · À 1–1 en sets, le padel embarqué démarre un troisième set et le profil super tie-break importé démarre un jeu décisif à 0–0. Dans ce profil, 10–9 continue et 11–9 conclut le match 2–1. **UNDO** rouvre le super tie-break à son score précédent.

| Critères | Résultat et vérification |
| --- | --- |
| AC-1, AC-6, AC-10 | OK · Scénarios de reprise et de sélection. Sur Android 17, annulation du changement de mode et réimport avec reprise du match sous ses règles initiales. |
| AC-2, AC-3, AC-4, AC-11 | OK · Scénarios de points, jeux, sets, tie-break et annulation. Sur Android 17, la variante importée passe de 10–9 à la fin du match et revient au tie-break par annulation. |
| AC-5, AC-7 | OK · Commandes tactiles et tests instrumentés de la MediaSession. Titres exacts et mise en page des points à trois chiffres couverts par les tests JVM. |
| AC-8, AC-9 | OK · Scénarios du catalogue et de validation YAML. Fichier d’exemple chargé depuis le sélecteur Android avec le réseau désactivé. |

Le build debug et le lint passent avec 71 tests JVM, dont 18 [scénarios Gherkin](../app/src/test/resources/features/), et 8 tests instrumentés sur l’émulateur Android 17. L’affichage des titres sur montre physique reste à tester.
