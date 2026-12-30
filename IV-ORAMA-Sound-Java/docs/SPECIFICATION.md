# IV-ORAMA Sound — Spécification et feuille de route

**Version du document :** 0.1 — 24 décembre 2026  
**Statut :** cahier des charges initial ; aucun résultat expérimental ni code livré.  
**Projet :** recherche mathématique et acoustique, dans la continuité d’IV-ORAMA.

## 1. Vision et objectif

Étudier comment des lois mathématiques explicites permettent de caractériser la cohérence, la complexité et l’harmonie des structures sonores, sans LLM, réseau neuronal, ni apprentissage sur un corpus musical.

Le projet doit associer trois dimensions : un moteur mathématique explicable, un laboratoire de simulation et d’analyse acoustique, et une application Android d’écoute et d’évaluation perceptive. L’utilisateur doit pouvoir confronter les mesures mathématiques à ce qu’il entend, comparer des expériences et sauvegarder ses appréciations.

**Hypothèse à tester :** certaines combinaisons de mécanismes mathématiques peuvent présenter des propriétés acoustiques et structurelles favorisant une perception harmonieuse. Ni la beauté universelle ni la supériorité d’un modèle ne sont présumées.

## 2. Périmètre et principes

- Moteur Java pur, déterministe lorsque la configuration et la graine le permettent.
- Mathématiques, acoustique, analyse spectrale et informationnelle indépendantes des interfaces.
- Modèles activables séparément puis combinables ; résultat explicable et reproductible.
- Écoute et évaluation sur Android, notamment sur le Galaxy Z Fold 5.
- Pas de corpus d’entraînement, pas de réseau obligatoire pour le noyau.
- Documentation concise et tests à chaque livraison ; pas de résultats fictifs présentés comme mesurés.
- Le projet n’a pas pour objectif initial de reproduire Suno ni de mesurer objectivement la beauté.

## 3. Modèles de recherche

| Modèle | Principe | Objet mesurable | Priorité |
|---|---|---|---|
| Oscillatoire | π, sinusoïdes, phase | Fréquence, périodicité, amplitude | P0 |
| Spectral | Fourier, séries harmoniques | Spectre, harmonicité, timbre | P0 |
| Exponentiel | e, enveloppes, décroissance | Énergie, transitoires, attenuation | P0 |
| Pythagoricien / rapports | Rapports entiers, intonation naturelle, tempérament égal | Écart des intervalles, consonance | P0 |
| Géométrique | Nombre d’or, Fibonacci, symétries | Proportions et régularités | P1 |
| Informationnel | Entropie de Shannon | Diversité, incertitude, redondance | P1 |
| Topologique | Graphes pondérés | Distance, connectivité, compatibilité | P1 |
| Probabiliste | Chaînes de Markov | Distribution et coût des transitions | P1 |
| Fractal | Autosimilarité | Similarité à plusieurs échelles | P2 |
| Arithmétique | Nombres premiers, séries, fonction zêta | Structures et corrélations à explorer | P2 |
| Chaotique | Systèmes dynamiques bornés | Sensibilité, stabilité, variation | P2 |
| Hybride ORAMA | Combinaison explicite des modèles | Contribution marginale et cohérence | P2 |

Fourier, les oscillations, la décroissance et les rapports de fréquence ont une base mathématique établie. La pertinence perceptive du nombre d’or, de Fibonacci, des nombres premiers et de zêta demeure une hypothèse expérimentale. Le projet doit pouvoir obtenir un résultat négatif sur ces pistes.

### Règles acoustiques communes

- Fréquence et durée exprimées en Hz et secondes ; phase en radians.
- Modélisation normalisée, séparation de l’amplitude et de la fréquence, contrôle des valeurs finies.
- Contrôle de Nyquist et de l’aliasing ; fréquence d’échantillonnage explicite (48 kHz par défaut envisagé, configurable).
- Analyse FFT avec longueur, fenêtre et résolution documentées ; pas de précision revendiquée au-delà de la résolution.
- Contrôle des discontinuités, de l’écrêtage et des niveaux ; ne jamais confondre normalisation et amélioration perceptive.
- Pour chaque expérience : paramètres, hypothèses, graine éventuelle, version des modèles et données d’évaluation conservés.

## 4. Architecture prévisionnelle

Maven multimodule. JVM de développement Java 21 ; noyau ciblant un sous-ensemble Java 17 compatible avec Android, à vérifier par la compilation Android. Pas de Spring dans le noyau ; API ou interface de bureau optionnelles.

| Module | Responsabilité |
|---|---|
| orama-sound-core | Contrats, unités, validation, configuration, identité d’expérience |
| orama-sound-math | Modèles numériques fondamentaux |
| orama-sound-acoustics | Modèles de signal, enveloppes, rapports fréquentiels |
| orama-sound-spectral | Analyse FFT, spectres et caractéristiques |
| orama-sound-harmony | Indicateurs acoustiques et relations d’intervalles |
| orama-sound-pattern | Structures géométriques, fractales et arithmétiques |
| orama-sound-entropy | Entropie, chaînes de Markov et relations informationnelles |
| orama-sound-coherence | Calcul de l’OSCI, contributions et couverture |
| orama-sound-experiment | Protocoles, témoins, mesures, rapports et reproductibilité |
| orama-sound-lab | Interface de visualisation (bureau, facultative) |
| orama-sound-android | Application Android ; présentation, écoute, saisie OSPI |

Contrats de données versionnés : configuration d’expérience, description des paramètres fréquentiels et temporels, données acoustiques échantillonnées (format, taux, canaux), rapport des mesures, appréciation perceptive. Les adaptateurs de lecture et les E/S restent hors du cœur mathématique ; aucune dépendance Android ou Java Sound dans les modules centraux.

## 5. Indices OSCI et OSPI

**OSCI — ORAMA Sound Coherence Index :** indice structurel expérimental entre 0 et 100.

| Famille | Poids initial (hypothèse) |
|---|---:|
| Consonance acoustique | 25 % |
| Cohérence harmonique | 20 % |
| Cohérence rythmique | 15 % |
| Répétition et variation | 15 % |
| Complexité informationnelle | 10 % |
| Symétrie structurelle | 10 % |
| Proportions temporelles | 5 % |

OSCI = somme(poids × scores applicables) / somme(poids applicables). Rapporter explicitement les scores, les poids, les critères non applicables et le taux de couverture. Si aucun critère n’est applicable, résultat non calculable. Les scores ne sont comparables que lorsque les critères et conditions le permettent.

**OSPI — ORAMA Sound Perception Index :** appréciation de l’auditeur. Cinq critères notés de 1 à 5 : harmonie, douceur acoustique, cohérence, originalité perçue et plaisir d’écoute. Conversion initiale proposée : 0 à 100 selon (moyenne − 1) × 25. Ce barème est provisoire ; afficher aussi les notes brutes. Sans évaluation complète, aucun score global.

Comparer OSCI et OSPI indépendamment ; ni calibration ni optimisation sur le corpus de confirmation. Un écart n’est pas automatiquement une erreur : il constitue une observation à analyser.

## 6. Application Android : Sound Lab

- Sélection des expériences, modèles et configurations ; visualisation de la forme d’onde et du spectre.
- Lecture des données sonores expérimentales disponibles, notamment PCM/WAV, par adaptateur Android (AudioTrack ou lecteur adapté).
- Lecture, arrêt, répétition, volume initial modéré, transitions sans à-coups, gestion des interruptions et de la sortie audio.
- Écoute individuelle et comparaison A/B en aveugle ; ordre aléatoire, identités des modèles masquées jusqu’à la notation et niveaux de présentation comparables.
- Saisie des cinq critères OSPI et commentaire libre ; affichage OSCI après notation en mode aveugle.
- Historique local, export JSON/CSV et partage volontaire des rapports et fichiers expérimentaux.
- Calculs et traitement hors du thread d’interface ; possibilité d’annuler les expériences.
- Fonctionnement hors connexion pour les données locales ; aucun serveur imposé.
- Validation réelle sur le Galaxy Z Fold 5 avant la livraison Android. Les performances et la compatibilité exactes restent à mesurer.

## 7. Documentation obligatoire — README de chaque modèle

Chaque modèle mathématique dispose d’un README.md autonome et court (cible : 1 page, environ 200 à 350 mots), placé dans son répertoire ou dans docs/models/. Les noms de fichiers seront stables.

Liste minimale :
- oscillation-pi/README.md
- fourier-harmoniques/README.md
- exponentielle-e/README.md
- rapports-pythagoriciens/README.md
- geometrie-fibonacci-phi/README.md
- entropie-shannon/README.md
- graphes/README.md
- markov/README.md
- fractales/README.md
- arithmetique-premiers-zeta/README.md
- chaos/README.md
- hybride-orama/README.md

**Gabarit commun (obligatoire, sans duplication inutile) :**

1. But du modèle : problème traité en deux phrases.
2. Fondement mathématique : formule(s), variables, unités et hypothèses.
3. Application acoustique : entrées, sorties, interprétation.
4. Paramètres : valeurs par défaut, domaine admissible, effets attendus.
5. Validation : 2 à 4 tests et résultats réellement mesurés, ou statut « à valider ».
6. Limites : ce que le modèle ne démontre pas et risques d’interprétation.
7. Références : sources mathématiques ou bibliographiques pertinentes.

README.md et README.txt à la racine : objectif, architecture, prérequis, commandes de compilation/test, procédure d’expérience et lien vers les README des modèles. CHANGELOG.md : évolutions et corrections versionnées. Rapport de validation séparé par livraison. Un modèle non documenté n’est pas considéré comme livré.

## 8. Feuille de route

| Version | Livrable | Critère de passage |
|---|---|---|
| 0.1.0 | Contrats, oscillations, rapports, Fourier et exponentielles ; squelette Maven | Tests analytiques, validation des paramètres, README P0 |
| 0.2.0 | Analyse spectrale, harmonicité et consonance | Spectres de référence, comparaison d’accordages, tests de Nyquist/aliasing |
| 0.3.0 | Structures géométriques et arithmétiques | Tests Fibonacci, proportions, symétrie, témoins ; README |
| 0.4.0 | Shannon, graphes et Markov | Entropie de référence, matrices valides, graines reproductibles |
| 0.5.0 | OSCI multivarié et contributions | Scores bornés, couverture, ablation de chaque modèle, résultats exportables |
| 0.6.0 | Prototype Android, lecture et visualisation | Installation, écoute/arrêt, contrôles de niveau, exécution locale vérifiée |
| 0.7.0 | OSPI, comparaisons A/B et historique | Notation en aveugle, exports, lien reproductible expérience/évaluation |
| 0.8.0 | Modèles fractal, chaotique et hybride ; validation comparative | Benchmarks, témoins, mesures indépendantes, absence de régression critique |
| 1.0.0 | Laboratoire autonome et documenté | Critères techniques atteints, limites déclarées, tests et rapports archivés |

Versions et seuils pourront être précisés après les premiers résultats, sans élargir le périmètre au détriment de la rigueur. Aucun passage automatique si un test critique échoue.

## 9. Première livraison : chantier 0.1.0

Construire le noyau, sans développer encore l’interface Android :

- FrequencyRatioCalculator : rapports, validation et écarts.
- HarmonicSeriesModel : représentation et analyse des harmoniques.
- ExponentialEnvelope : décroissance et validation des paramètres.
- ConsonanceEvaluator : premier indicateur expérimental, limites explicites.
- SpectralAnalyzer : contrats et tests de référence, FFT complète si validée.
- ExperimentConfig / ExperimentReport : unités, paramètres, version, graine et résultats.
- Maven, JUnit 5, paramètres YAML, README racine et README des modèles P0.

Tests minimaux : rapport 2:1, fréquence et phase, amplitudes théoriques, décroissance exponentielle, spectre de référence, valeurs invalides (NaN, infinis, fréquence non positive), déterminisme, bornes et comportement aux limites. Une FFT dispose d’une tolérance documentée adaptée à la résolution. Ne pas inventer les résultats des tests.

Livraison attendue : archive ZIP des sources, rapport des tests exécutés, documentation par modèle, liste des limites et prochaine étape. Les seuils de performance seront définis après la première mesure.

## 10. Stratégie de validation

- Vérifier les résultats analytiques indépendamment de l’OSCI.
- Comparer chaque modèle à un témoin et à sa désactivation (ablation).
- Mesurer la stabilité des résultats et la sensibilité aux pondérations.
- Pour l’écoute : mêmes conditions, niveau comparable, ordre randomisé, appréciations indépendantes.
- Séparer l’étalonnage et la confirmation ; publier aussi les résultats négatifs.
- Documenter taille des échantillons, incertitude et limites des conclusions.
- Benchmarks JMH si pertinents, et mesures de calcul/mémoire sur Android ; aucune promesse de temps sans mesure.

## 11. Décisions et suivi

**Décisions initiales :** Java pur, Maven, Java 21 pour le développement et compatibilité Java 17 à vérifier, Android comme cible d’évaluation, documentation succincte par modèle, deux indices indépendants.

**À confirmer après expérimentation :** pondérations, formules détaillées des indicateurs, seuils acoustiques, format de stockage Android, intérêt des modèles expérimentaux, corrélation OSCI/OSPI.

**État du projet au 24/12/2026 :** spécifications définies ; démarrage de la V0.1.0 à réaliser. Ce document est la référence évolutive de la feuille de route ; toute modification importante doit être versionnée.
