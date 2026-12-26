# Chaînes de Markov empiriques — V0.4.0

**But.** Comparer la prévisibilité du prochain niveau RMS à celle d'un ordre mélangé, sans créer de signal.

**Mathématiques.** P(j|i)=Cᵢⱼ/Σⱼ Cᵢⱼ pour une ligne observée. Une ligne sans transition est entièrement null (aucune transition inventée). H(Xsuivant|Xactuel) est la moyenne des entropies de ligne, pondérée par les effectifs de transitions sortantes. L'autopersistence est le nombre de boucles / nombre de transitions.

**Code.** MarkovChainEstimator et InformationAnalyzer. Témoin : 199 permutations Fisher–Yates des mêmes états, seed 97 par défaut ; histogramme identique. Moyenne, quantiles 5/95 % et fraction de queue inférieure corrigée +1, non p-value confirmatoire. Aucune simulation de chaîne n'est rendue en son.

**Validation.** Une séquence alternée a une entropie conditionnelle nulle malgré une entropie marginale positive. Les matrices à effectifs connus, lignes non observées, silence, ordre mélangé, reproductibilité ont été vérifiés. Sur les WAV : 0,34787 contre 1,68925 bits témoin pour le frappé ; 0,89728 contre 1,20738 pour le continu. Les 199 permutations des deux cas sont reproduites indépendamment en Python.

**Limites.** Il s'agit d'une estimation en échantillon de dépendance à un seul pas, non d'une mesure de prédiction hors échantillon. Les blocs sont corrélés par construction physique ; le témoin mélangé est illustratif, pas une population sonore. Une faible entropie n'est pas forcément préférable. Pas d'entraînement sur chansons, aucune note OSCI.
