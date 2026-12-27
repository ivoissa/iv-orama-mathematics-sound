# Dynamique non linéaire et descripteurs de chaos — V0.5.0

**But.** Distinguer une référence mathématique connue des propriétés descriptives d'une série acoustique observée.

**Logistique.** LogisticMapStudy calcule x(n+1)=r x(n)(1−x(n)), puis le seul résumé λ≈moyenne ln|r(1−2x)| après transitoire. Aucun flux audio ni série musicale n'est produit. Références fixées r=2,8 et r=4, x₀=0,1234567, 1000 transitoires, 10000 itérations. Dérivée nulle : résultat non fini annoncé explicitement.

**Sons existants.** OrdinalPatternAnalyzer mesure l'entropie des rangs d'une fenêtre de dimension 3 par défaut, normalisée par log₂(3!) ; égalités exactes ou proches exclues, couverture reportée. RecurrenceAnalyzer construit des vecteurs retardés (dimension 3, retard 1), normalisés min–max ; distance RMS ≤0,1. Les paires séparées d'au plus deux indices sont exclues par fenêtre de Theiler. Taux de récurrence et fraction des points récurrents en diagonales d'au moins deux points (triangle supérieur) sont rapportés. Pas d'estimation de Lyapunov sur le son.

**Validation.** Références logistiques λ≈−0,22314 et λ≈0,69309 ; rangs monotones/alternés, égalités et récurrence périodique vérifiés. Python indépendant reproduit les descripteurs et 199 témoins de permutation pour l'entropie ordinale.

**Limites.** Entropie ordinale élevée ou fraction diagonale élevée ne prouvent ni le chaos ni le caractère déterministe d'un son. Une décroissance monotone peut induire des récurrences. Les résultats dépendent du retard, de l'échelle et du seuil. Aucune qualité perceptive n'est calculée.

**Référence.** C. Bandt et B. Pompe, Permutation Entropy: A Natural Complexity Measure for Time Series (2002), https://doi.org/10.1103/PhysRevLett.88.174102 ; définition standard de la carte logistique et de la moyenne logarithmique des dérivées.
