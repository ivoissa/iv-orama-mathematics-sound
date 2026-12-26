# IV-ORAMA Sound 0.4.0 — Rapport de validation

**Date :** 24 décembre 2026. **Statut :** version expérimentale validée hors ligne. 
**Périmètre :** psychoacoustique exploratoire (phase 0.3.1 intégrée), Shannon, graphes et Markov. Analyse uniquement de données existantes ; ni synthèse musicale, ni OSCI, ni application Android livrée.

## 1. Tests et non-régression

**123/123 cas réussis ; 88 repris (2 assertions de schéma JSON mises à jour), 35 nouveaux.**

| Famille | Nouveaux tests |
|---|---:|
| Configuration | 2 |
| Partiels et harmonicité | 6 |
| Rugosité | 6 |
| Battements | 2 |
| Équilibre spectral | 1 |
| Shannon | 5 |
| Graphes | 3 |
| Markov | 3 |
| États RMS et témoins | 5 |
| WAV et schéma | 2 |
| **Total** | **35** |

8 modules compilés séparément ; 9 POM XML valides ; 76 classes de version majeure 61 (Java 17). OpenJDK runtime 21.0.13.1 ; compiler jdk.compiler avec -source 17 -target 17 car ct.sym absent. Maven/JUnit non exécutés (Maven absent), exécution sur JDK 17 et liens API non certifiés. Tests historiques réutilisés par l'adaptateur JUnit.

Les deux WAV sont inchangés. Tous les résultats JSON V0.3.0 identiques hors métadonnées de version et texte de statut OSCI. Réexécution des rapports V0.4.0 identique octet pour octet. Logs et bases historiques inclus.

## 2. Indicateurs psychoacoustiques exploratoires

Sur les cinq bandes de pics disjointes ±2 bins à la résolution de base N=16384. L'analyse moyenne n'établit pas la présence simultanée des composantes. Paramètres : grille candidate 50–2000 Hz, harmoniques 1..16, tolérance 20 cents ou un bin (plafonnée à f0/4), au moins deux multiples distincts ; maximiser la puissance correspondant à la grille. Proxy de rugosité type Sethares, normalisé et pondéré par racines des puissances ; pas de calibration perceptive. Voir README psychoacoustique et références.

| Indicateur | Bol frappé | Bol continu |
|---|---:|---:|
| Couverture spectrale des 5 bandes | 95,70 % | 98,77 % |
| Grille candidate, Hz (non fondamentale) | 160,839 | 186,461 |
| Pics ajustés / cinq | 2 | 3 |
| Fraction de la puissance spectrale totale ajustée | 71,97 % | 98,62 % |
| Fraction ajustée de la puissance des pics HORS pic dominant | 3,03 % | 69,44 % |
| Proxy moyen de rugosité (0–1) | 0,23075 | 0,21635 |
| Poids d'amplitude des paires (non normalisé) | 0,75019 | 0,12729 |
| Candidats de battements résolus ≤20 Hz | 0 | 0 |
| Centroïde des bandes retenues, Hz | 1160,81 | 931,14 |
| Dispersion des bandes, Hz | 523,38 | 53,49 |

Le bol continu s'ajuste davantage à cette grille spectrale, y compris au-delà du pic dominant. **Cela ne démontre ni sa fondamentale, ni sa consonance perceptive, ni sa supériorité sonore.** Le proxy de rugosité est légèrement inférieur, mais la différence et les poids d'amplitude ne sont pas calibrés. Aucun candidat de battement à ces seuils ne prouve pas l'absence de battements physiques : spectre moyen, séparation de cinq bins et seuils limitent la détection.

## 3. Entropie, graphes, Markov

Quatre états relatifs au maximum RMS, délimités à −40, −20 et −6 dB ; blocs complets de 100 ms. Shannon empirique sur la distribution ; graphe dirigé des transitions adjacentes ; Markov du premier ordre avec lignes non observées nulles ; entropie conditionnelle pondérée. 199 témoins de permutation préservent l'histogramme mais mélangent l'ordre, seed 97. Fractions de queue descriptives corrigées +1 (pas p-values).

| Mesure | Bol frappé | Bol continu |
|---|---:|---:|
| Blocs complets | 300 | 400 |
| Effectifs état 0 / 1 / 2 / 3 | 153 / 78 / 41 / 28 | 3 / 30 / 267 / 100 |
| Entropie marginale Shannon (max 2 bits) | 1,71246 | 1,22247 |
| Transitions observées | 299 | 399 |
| Arêtes dirigées distinctes | 11 | 10 |
| États visités | 4 | 4 |
| Composantes fortement connexes | 1 | 1 |
| Persistance (même état) | 93,65 % | 72,93 % |
| Entropie conditionnelle (bits) | 0,34787 | 0,89728 |
| Moyenne conditionnelle des témoins (bits) | 1,68925 | 1,20738 |
| Fraction de témoins au moins aussi prévisibles (+1) | 0,5 % | 0,5 % |

Matrices directionnelles présentes dans les rapports JSON. Le bol frappé a une grande diversité marginale mais change rarement de classe du fait de sa décroissance. Le continu a moins de diversité d'amplitude et davantage de variation locale. Les deux séquences comportent un ordre plus prédictible que les permutations, sans en déduire une préférence humaine. La comparaison est en échantillon et sensible aux seuils, blocs, et distributions.

## 4. Contrôles indépendants

Le script Python/NumPy verify_v4_reference.py réimplémente sélection de grille, noyau, balance, quantification RMS, Shannon, matrices, entropie conditionnelle et permutations Java seedées : les résultats des deux WAV concordent et les 199 contrôles sont reproduits. Les vérifications antérieures NumPy/V3 restent exécutées. Les références théoriques testées incluent grille entière, noyau rugosité maximum=1, entropie uniforme=2 bits, alternance à conditionnelle=0, lignes non observées et mélange des états. Aucune donnée sonore créée par ces tests.

## 5. Limites, choix et suite

- Deux références artificielles générées par IA ; aucun vrai bol mesuré, aucune évaluation d'écoute.
- Proxy exploratoire, spectre global et grille non unique ; pas de validation de la rugosité humaine, pas de score de beauté. La quantification et les paramètres ne sont pas calibrés.
- Conservation de tous les résultats négatifs V0.3.0 ; aucun poids OSCI n'est encore attribué.
- Fractales, chaos et hybride global à développer ; analyse temporelle de partiels et validation perceptive restent ouvertes. Prochaine étape : modèles fractals/chaotiques descriptifs et contrôles, puis OSCI sous réserve d'une validation perceptive.
- Maven/JUnit et JDK complet/Android à certifier.

**Références psychoacoustiques :** Sethares (1993) https://sethares.engr.wisc.edu/papers/consance.html ; paramétrisation numérique https://pmc.ncbi.nlm.nih.gov/articles/PMC7515022/ ; Harrison et Pearce (2020) https://pubmed.ncbi.nlm.nih.gov/31868392/.
