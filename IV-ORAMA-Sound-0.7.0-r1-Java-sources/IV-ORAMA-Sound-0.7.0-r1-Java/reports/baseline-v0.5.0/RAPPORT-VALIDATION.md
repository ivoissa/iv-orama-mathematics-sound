# IV-ORAMA Sound 0.5.0 — Rapport de validation

**Date :** 24 décembre 2026. **Statut :** version expérimentale validée hors ligne. 
**Périmètre :** Higuchi, entropie ordinale, récurrence, référence logistique et STFT. Analyse uniquement de données existantes ; ni synthèse musicale, ni OSCI, ni application Android livrée.

## 1. Tests et non-régression

**154/154 cas réussis ; 123 repris (assertions de schéma JSON mises à jour), 31 nouveaux.**

| Famille | Nouveaux tests |
|---|---:|
| Configuration | 2 |
| Higuchi | 5 |
| Entropie ordinale | 5 |
| Récurrence | 4 |
| Logistique | 4 |
| Dynamique et témoins | 2 |
| Caractéristiques spectrales locales | 4 |
| STFT | 3 |
| WAV et schéma | 2 |
| **Total** | **31** |

8 modules compilés séparément ; 9 POM XML valides ; 95 classes de version majeure 61 (Java 17). OpenJDK runtime 21.0.13.1 ; compiler jdk.compiler avec -source 17 -target 17 car ct.sym absent. Maven/JUnit non exécutés (Maven absent), exécution sur JDK 17 et liens API non certifiés. Les cas historiques restent accessibles par l'adaptateur JUnit. Les assertions portant sur les mêmes WAV réutilisent leur rapport pour réduire le temps de test ; le test de déterminisme lance une analyse indépendante.

Les deux WAV sont inchangés. Tous les résultats JSON V0.4.0 identiques hors métadonnées version et texte de statut OSCI. Réexécution des rapports V0.5.0 identique octet pour octet. Logs et bases historiques inclus.

## 2. Modèles multiscales et non linéaires

Séries RMS des blocs complets de 100 ms. Higuchi : pente log L(k) vs log(1/k), k=1..16. Entropie ordinale dimension 3, log₂(3!) comme maximum, égalités exclues (tolérance relative 1e-12). Récurrence : vecteurs retardés dimension 3, lag 1, distance RMS normalisée ≤0,1, fenêtre de Theiler 2, diagonales ≥2 points sur triangle supérieur. 199 permutations des mêmes amplitudes (seed 113) pour témoins Higuchi/ordinal, fraction inférieure descriptive corrigée +1.

| Indicateur | Bol frappé | Bol continu |
|---|---:|---:|
| Blocs RMS | 300 | 400 |
| Dimension de Higuchi estimée | 1,67783 | 1,91666 |
| R² de l'ajustement multiscalaire | 0,98497 | 0,99520 |
| Moyenne Higuchi des témoins | 1,99870 | 2,00053 |
| Entropie ordinale normalisée | 0,96572 | 0,97853 |
| Moyenne ordinale des témoins | 0,99681 | 0,99782 |
| Fenêtres ordinales valides / possibles | 294/298 | 398/398 |
| Paires récurrentes / éligibles | 25991/43660 | 8784/78210 |
| Taux de récurrence | 59,53 % | 11,23 % |
| Fraction parallèle en diagonales | 99,81 % | 75,51 % |

Dans les deux cas, fraction de témoins au moins aussi bas = 0,005 (corrigée +1) pour Higuchi et ordinal. Ce n'est pas une p-value confirmatoire.

Le frappé est moins irrégulier selon la mesure multi-échelle et plus récurrent dans ses amplitudes RMS. Un signal avec décroissance lente et monotone peut produire beaucoup de récurrences et des lignes diagonales. Aucune conclusion de chaos déterministe, fractalité physique ou préférence auditive ne peut en être tirée. Les échelles et l'ajustement fini sont explicitement rapportés.

### Références logistiques purement mathématiques

x(n+1)=r x(n)(1−x(n)), x₀=0,1234567, transitoire 1000, 10000 itérations. Moyenne de ln|r(1−2x)| :
- r=2,8 : −0,2231435513 (référence stable).
- r=4 : 0,6930893191 (référence à exposant positif, proche de ln 2).

Ces résultats sont ceux de la carte logistique, **pas** des sons. Aucun flux audio n'est généré. Une dérivée nulle entraîne un statut explicite sans valeur finie.

## 3. Évolution spectrale STFT

Hann périodique, N=8192, hop 4096, 48 kHz ; résolution 5,859375 Hz/bin, fenêtre ~170,67 ms, pas ~85,33 ms. Moyenne des puissances sur canaux. Seuil actif de puissance non DC relatif au maximum global : −40 dB. Fenêtres complètes, fin incomplète déclarée ; métriques null si inactive ; flux de variation totale uniquement entre fenêtres adjacentes actives.

| Indicateur | Bol frappé | Bol continu |
|---|---:|---:|
| Fenêtres complètes | 350 | 467 |
| Fenêtres actives | 134 | 462 |
| Échantillons finaux non fenêtrés | 2304 | 3072 |
| Moyenne du bin dominant, Hz | 1172,18 | 940,57 |
| Écart-type du bin dominant, Hz | 561,39 | 154,06 |
| Centroïde spectral moyen actif, Hz | 1155,72 | 967,76 |
| Entropie spectrale moyenne normalisée | 0,21046 | 0,13099 |
| Flux spectral moyen (0–1) | 0,16773 | 0,19897 |
| Flux maximal | 0,65065 | 0,81946 |
| Paires de fenêtres actives | 132 | 458 |

Le bol continu possède une moindre dispersion du bin dominant et une entropie spectrale moyenne inférieure. Son flux moyen est toutefois légèrement supérieur : **la stabilité de la fréquence dominante n'implique pas que la distribution complète des puissances varie moins**. Les fréquences dominantes sont des valeurs de bins, pas des fondamentales suivies. La sélection des fenêtres actives et les durées des deux fichiers diffèrent ; pas de classement d'harmonie/qualité.

## 4. Contrôles indépendants

Python/NumPy verify_v5_reference.py réimplémente les mesures de Higuchi, l'entropie ordinale, les paires récurrentes et lignes diagonales, la logistique, les 199 permutations exact-seed, et vérifie chaque fenêtre STFT active (puissance, bin, centroïde, dispersion, entropie, flux). Les deux fichiers concordent ; 350+467 fenêtres et 132+458 flux confirmés. Les contrôles historiques V0.1–V0.4 restent exécutés. Aucun son n'est créé pour ces tests numériques.

## 5. Limites et prochaine étape

- Deux références artificielles générées par IA, non mesurées sur bol physique, aucune écoute indépendante.
- Descripteurs multiscales et non linéaires non calibrés perceptivement, pas de preuve de fractalité, chaos ou autosimilarité universelle.
- STFT moyen par canal, pas de suivi de partiels physiques ni d'estimation de fondamentale. Seuil et résolution configurables.
- Le modèle hybride OSCI est encore non implémenté : les poids ne sont pas validés. Android, Maven/JUnit et compatibilité API Java 17 complète restent à certifier.
- Étape suivante : protocole d'évaluation perceptive et validation/ablation des familles d'indicateurs ; approfondissement psychoacoustique temporel, puis modèle hybride explicable avec ses limites.
