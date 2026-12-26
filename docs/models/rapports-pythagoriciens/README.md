# Rapports fréquentiels et proxy de consonance — V0.2.0

**But.** Comparer des fréquences par rapports et distances logarithmiques ; caractériser expérimentalement la proximité d'un rapport rationnel simple. Ce score ne représente pas encore une mesure perceptive validée.

**Mathématiques.** r=f₂/f₁ ; cents(r)=1200 log₂(r). Tempérament égal : 2^(k/12), k en demi-tons. Le proxy examine les fractions irréductibles p/q entre 1 et 2, termes bornés (2–64). Pour chaque fraction, erreur δ en cents, score = 100 exp(-0,5(δ/τ)²) × 3/(p+q+1) ; τ>0 en cents. Le meilleur score combiné est retenu, pas forcément le rapport géométriquement le plus proche. Cette pénalité de complexité est une proposition ORAMA non calibrée. L'unisson exact atteint 100 ; l'octave et la quinte ont volontairement un score inférieur.

**Code.** FrequencyRatioCalculator (acoustics) et ConsonanceEvaluator (harmony). τ=10 cents et termes ≤16 employés dans les tests à titre d'exemple. Pas de repliement d'octave automatique : le proxy rejette les rapports hors [1,2].

**Validation.** Octave 2:1, quinte 3:2, tempérament égal, écart d'environ 1,955 cents entre quinte pure et tempérée ; vérification des bornes du proxy sur 1 001 rapports ; domaines invalides, valeurs non finies et overflow rejetés.

**Limites.** Aucun modèle de bandes critiques, rugosité, timbre ou contexte harmonique. Aucune note OSCI. Comparaison perceptive indépendante nécessaire avant toute adoption de ce score.

**Référence.** Intervalles logarithmiques, rapports simples et définition du cent.

**Application V0.2.0.** PeakRelations prend pour référence le plus fort pic affiné (pas une fondamentale). Les rapports ordonnés supérieurs à deux sont ramenés dans [1,2] en conservant le nombre d’octaves retirées. Sur le bol continu artificiel, les deux premiers candidats à la résolution de base donnent 1,99572, soit −3,71 cents par rapport à 2:1. L’indicateur de proximité reste non calibré et n’est pas un OSCI.
