# IV-ORAMA Sound 0.3.0 — Rapport de validation

**Date :** 24 décembre 2026. **Statut :** version expérimentale validée hors ligne. 
**Périmètre :** Fibonacci, nombre d'or, nombres premiers, rapports arithmétiques, zêta réelle, symétrie et témoins reproductibles. Pas de génération de musique, pas d'OSCI, aucune mesure perceptive.

## 1. Résultat des tests et non-régression

**88/88 cas passés, aucun échec.** 56 cas repris de la V0.2.0, dont une assertion de numéro de schéma JSON actualisée, 32 nouveaux.

| Famille nouvelle | Tests |
|---|---:|
| Configuration et budget | 2 |
| Fibonacci exact et ratios | 5 |
| Nombre d'or et distances | 3 |
| Premiers et rapports | 5 |
| Zêta réelle et encadrement de série | 3 |
| Symétrie et contrôles | 7 |
| Ratios et contrôles | 5 |
| Référence WAV et schéma 3 | 2 |
| **Total nouveaux** | **32** |

7 modules compilés séparément, 53 fichiers .class de version majeure 61, 8 POM XML valides. OpenJDK runtime 21.0.13.1 ; compiler jdk.compiler avec -source 17 -target 17 car ct.sym absent. Maven/JUnit non exécutés (Maven absent), exécution sur JDK 17 et liens API non certifiés. Les 88 cas sont exposés à JUnit via le même adaptateur. Logs compilation.log et tests.log.

Les mesures et sections analytiques V0.2.0 sont identiques pour les deux WAV : comparaison de tous les champs des rapports historiques hors version de schéma, moteur et texte de statut OSCI. Les WAV sont identiques, SHA-256 vérifié. Réexécution des rapports V0.3.0 identique octet pour octet. Rapports précédents archivés.

## 2. Protocole expérimental

Deux WAV artificiels de bol tibétain (30 s frappé, 40 s continu), non enregistrés sur un instrument physique. À la résolution de base N=16384, quatre rapports observés par fichier issus des cinq pics candidats de V0.2.0, référence = pic le plus fort (pas la fondamentale), conversion en rapport ordonné et repliement dans [1,2].

Références fixées : φ seul (1 valeur), F(n+1)/F(n) pour n=2..12 (11 valeurs), p/q pour p,q premiers distincts ≤31 et 1<p/q≤2 (21 valeurs). Distance absolue en cents au plus proche référentiel, moyenne sur quatre ratios. Chaque famille est comparée aux mêmes 999 tirages témoins de quatre ratios uniformes en cents (seed 73). La référence plus dense se trouve mécaniquement avantagée en distance brute : ne pas comparer naïvement les modèles entre eux.

Fraction de queue descriptive : (1 + nombre de contrôles au moins aussi proches)/(1 + nombre de contrôles valides). En symétrie, fraction supérieure (contrôles au moins aussi symétriques). Tolérance d'égalité 1e-10 ; quantiles d'ordre plancher de (n−1) × q. Modèle nul arbitraire, rapports dépendants et échantillon de deux sources ; pas de p-value confirmatoire, pas de généralisation perceptive.

## 3. Résultats géométriques et arithmétiques

Distances moyennes à la famille de références, en cents : plus petit = plus proche.

| Modèle | Bol frappé | Bol continu | Moyenne des témoins appariés |
|---|---:|---:|---:|
| Nombre d'or | 574,00 | 486,87 | 341,51 |
| Fibonacci | 462,84 | 298,65 | 225,62 |
| Rapports de premiers | 33,77 | 36,80 | 23,82 |

| Fraction de témoins au moins aussi proches (corrigée +1) | Bol frappé | Bol continu |
|---|---:|---:|
| Nombre d'or | 97,9 % | 88,9 % |
| Fibonacci | 98,5 % | 76,1 % |
| Rapports de premiers | 78,0 % | 84,1 % |

**Conclusion limitée :** pour chacune des trois familles, les distances observées sur nos deux références sont supérieures aux moyennes de leurs témoins. Aucun avantage de proximité n'est observé dans ce protocole. Cela ne réfute pas un rôle possible dans d'autres structures ou conditions d'écoute. Ces résultats ne sont pas utilisés pour fabriquer un score OSCI.

## 4. Symétrie temporelle

Score miroir normalisé S = 1−Σ|a−b|/Σ(a+b) sur les blocs RMS complets de 100 ms. Le centre impair est exclu. Comparaison à 999 permutations Fisher–Yates mêmes amplitudes, seed dérivé ; contraste = 1−min/max.

| Indicateur | Bol frappé | Bol continu |
|---|---:|---:|
| Blocs complets | 300 | 400 |
| Score S observé | 0,02907 | 0,71764 |
| Moyenne S des permutations | 0,19464 | 0,71238 |
| Quantile 5 % | 0,12230 | 0,69373 |
| Quantile 95 % | 0,27155 | 0,73197 |
| Fraction supérieure de témoins corrigée | 100 % | 33,0 % |

Le bol frappé est nettement asymétrique temporellement (compatibilité avec sa décroissance localement observée en V0.2.0). Le continu est proche de la moyenne des permutations ; le score brut de 0,718 ne démontre pas une organisation miroir particulière.

## 5. Zêta réelle — référence purement mathématique

N=10 000, s=2 : somme partielle mesurée = 1,6448340718480599. Reste intégral théorique compris entre 0,0000999900009999 et 0,0001 ; l'encadrement de la série contient π²/6 dans les tests, à tolérance numérique. ζ(4) également testée contre π⁴/90. La somme tronquée n'est pas une estimation acoustique ; les bornes sont analytiques, sans certification de l'arrondi flottant. Pas de zéros de Riemann ni de domaine complexe.

## 6. Contrôles indépendants et limites

- NumPy 2.3.5 : vérification historique des FFT, amplitudes, régression temporelle et pics à trois résolutions sur les deux WAV.
- Python indépendant (verify_v3_reference.py) : référence Fibonacci, crible naïf des premiers, distances et sélection des rapports, LCG Java Random reproduit selon sa spécification, statistiques des 6 séries de 999 contrôles, 2 séries de 999 permutations, symétrie et calcul zêta. Les 8 comparaisons passent, quantiles et fractions compris.
- Contrôles artificiels et non physiques, quatre ratios par fichier, aucune écoute indépendante, pas de test statistique confirmatoire. Les modèles géométriques sont des outils de description, pas des lois de la beauté.
- L'analyse s'effectue sur des données existantes. Aucun traitement ne crée ou ne modifie les échantillons audio.
- Maven/JUnit et Android toujours à valider dans un environnement complet.

**Prochaine étape V0.4.0 :** entropie de Shannon, graphes, chaînes de Markov ; conserver les résultats négatifs et ne pas fixer de pondération OSCI avant comparaison indépendante.
