# IV-ORAMA Sound 0.2.0 — Rapport de validation

**Date :** 24 décembre 2026. **Statut :** version expérimentale validée hors ligne ; compatibilité Maven/JUnit et API Java 17 à confirmer.

## 1. Résumé

Analyse temporelle RMS par blocs de 100 ms, régression exponentielle locale avec refus explicite, interpolation sous-bin des pics dominants, suppression conservatrice de maxima proches, comparaison FFT multirésolution et rapports entre pics observés. Pas de synthèse musicale, de rendu audio, de mesure psychoacoustique validée, d'OSCI ni d'Android.

**Tests exécutés : 56/56 réussis** (36 historiques inchangés et 20 nouveaux). Aucun échec. Six modules compilés séparément. 37 fichiers .class de version majeure 61 (Java 17) ; sept POM XML valides. OpenJDK runtime 21.0.13.1, compilateur via jdk.compiler. Maven absent et ct.sym absent : --release 17 impossible, compilation avec -source 17 -target 17 ; exécution sur JDK 17 et liens API non certifiés. L'adaptateur JUnit 5 existe mais n'a pas été exécuté. Logs : compilation.log et tests.log.

| Contrôles supplémentaires | Nouveaux cas |
|---|---:|
| Configuration avancée | 2 |
| Interpolation/filtrage et copie défensive | 6 |
| RMS et validation de la décroissance | 6 |
| Comparaison multirésolution | 1 |
| Rapports entre pics | 2 |
| Régression données/exécution et JSON | 3 |
| **Total** | **20** |

Tests analytiques : parabole logarithmique décalée de 0,25 bin, limite de séparation et seuil ; enveloppe numérique théorique λ=2 s⁻¹ retrouvée à ±0,002 s⁻¹ ; silence, plateau constant et intervalle insuffisant rejetés. Aucun son n'est créé par ces cas numériques.

## 2. Non-régression

Les deux WAV de la V0.1.0 sont conservés, identiques aux originaux. Les mesures historiques (SHA-256, métadonnées, niveaux, pleine échelle, configuration FFT et spectre complet rapporté) sont **exactement identiques** sur les deux fichiers, vérifiées par script indépendant par rapport aux rapports de la V0.1.0. Les anciens journaux/JSON sont archivés dans reports/baseline-v0.1.0. Les rapports V0.2.0 reproduits à l'identique octet pour octet. Schéma JSON 2, champ advanced ajouté ; les anciens champs spectrum sont préservés.

## 3. Analyse temporelle expérimentale

Sources : deux effets sonores générés par IA, non mesurés sur un bol physique ; aucun changement de niveau. RMS par blocs de 100 ms, régression de ln(RMS) en fonction du temps à partir du maximum, arrêt sous −35 dB relatif, uniquement blocs complets. Acceptation si ≥6 blocs, pente négative, baisse ≥10 dB, R² ≥0,85. Critères locaux provisoires, non universels.

| Indicateur | Bol frappé | Bol continu |
|---|---:|---:|
| Blocs RMS | 300 | 400 |
| Intervalle de fit, s | 0,7–11,3 | 35,9–40,0 |
| Nombre de blocs retenus | 106 | 41 |
| Baisse observée, dB | 35,00 | 31,11 |
| λ candidat, s⁻¹ | 0,41826 | 0,51775 |
| R² (espace ln RMS) | 0,97153 | 0,60136 |
| Décision | Ajustement local accepté | Rejet : qualité insuffisante |
| λ accepté, s⁻¹ | 0,41826 | non calculé |
| Constante de temps 1/λ, s | 2,39088 | non calculée |

L'ajustement du bol frappé est compatible avec une décroissance exponentielle sur la fenêtre définie, pas sur l'intégralité des 30 s. La valeur de R² du continu ne franchit pas le seuil ; le λ candidat n'est pas interprété comme un coefficient physique.

## 4. Analyse spectrale multirésolution

Même fenêtre de Hann périodique, ratio de recouvrement 50 %. Interpolation quadratique du log de trois puissances (±0,5 bin si valide) ; seuil de −40 dB par rapport au maximum des bins admissibles, séparation de cinq bins, première zone DC/Nyquist exclue des candidats.

| FFT | Largeur du bin, Hz | Pic affiné frappé, Hz | Pic affiné continu, Hz |
|---:|---:|---:|---:|
| 8192 | 5,859375 | 1447,450833 | 927,905982 |
| 16384 | 2,9296875 | 1447,547714 | 927,864013 |
| 32768 | 1,46484375 | 1447,614861 | 927,625976 |
| Écart max entre estimations | — | 0,164028 | 0,280007 |

Les deux pics dominants sont cohérents selon la tolérance définie : écart maximal inférieur ou égal au plus large bin (5,859375 Hz). Cette cohérence entre méthodes n'est pas une précision physique ni un intervalle de confiance : les chiffres sont conservés pour permettre les contrôles numériques. Les maxima trop proches sont filtrés mais cela ne démontre pas une séparation réelle des modes.

## 5. Relations entre pics

À N=16384 :
- Bol continu : candidats principaux 927,864 Hz et 1851,759 Hz ; rapport ordonné 1,995722 ; écart du rapport 2:1 = −3,707 cents. Il s'agit d'une proximité d'octave entre deux pics, sans identification de fondamentale.
- Bol frappé : 1447,548 Hz et 212,532 Hz ; rapport ordonné 6,810974 (repliement de deux octaves : 1,702743), le proxy sélectionne 12:7, écart −11,696 cents. Le proxy est une pénalité expérimentale de complexité et proximité ; il ne valide pas la consonance.
- Aucun OSCI calculé, ni classement qualitatif des sons.

## 6. Contrôles indépendants NumPy 2.3.5

Le script verify_numpy.py reproduit les mesures historiques (bases FFT). Le nouveau verify_v2_numpy.py relit les WAV en PCM, recalcule les RMS, ajuste la pente par polyfit, vérifie R² et décision, calcule sa propre FFT à trois tailles, puis contrôle tous les bins et tous les candidats raffinés, les fractions locales et les résultats de régression. Deux références × trois résolutions : six comparaisons spectrales passent ; deux séries de contrôles temporels passent. Tolérance centres interpolés 10⁻⁸ Hz et fractions 10⁻¹⁰ dans la comparaison logicielle ; ces tolérances ne sont pas des précisions de mesure physique. Les logs NumPy sont fournis.

## 7. Limites et prochaine étape

- L'analyse utilise des échantillons artificiels, pas des enregistrements physiques ; pas de validation perceptive.
- Ajustement sur RMS global, non par mode ; pas de modélisation des battements indépendante ni séparation des partiels physiques.
- Sélection des candidats avec seuil et séparation configurables ; l'écart entre pics ne suffit pas à démontrer leur indépendance.
- Indicateur rationnel non calibré, aucune rugosité psychoacoustique validée. Pas de comparaison subjective.
- Compatibilité Android, JDK 17 complet et Maven/JUnit à valider ; pas de benchmark de performance.
- V0.3.0 : fondations géométriques et arithmétiques (Fibonacci, φ, symétries, nombres premiers), contrôles et témoins ; poursuivre en parallèle la collecte de vrais bols.
