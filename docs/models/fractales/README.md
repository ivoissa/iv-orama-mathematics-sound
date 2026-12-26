# Fractales — analyse multi-échelle de Higuchi — V0.5.0

**But.** Décrire comment les variations de l'enveloppe RMS changent avec l'échelle temporelle, sans déduire une fractalité physique d'un ajustement fini.

**Mathématiques.** Sur une série de N valeurs normalisées par leur amplitude absolue maximale, pour chaque échelle k et décalage m=0..k−1, n=floor((N−1−m)/k). La longueur est [(N−1)/(n k²)] × Σⱼ|x(m+jk)−x(m+(j−1)k)|. L(k) est la moyenne des longueurs sur m. La pente de la régression log L(k) selon log(1/k) est une estimation de dimension de Higuchi ; R², échelles et longueurs sont conservés.

**Paramètres.** Blocs RMS complets de 100 ms ; max k=16 par défaut et ≤floor((N−1)/4). Au moins trois échelles positives. Série constante, courte ou budget dépassé : absence explicite d'estimation. 199 permutations des mêmes RMS pour comparer le comportement multi-échelle après mélange.

**Validation.** Droite numérique : dimension 1, R²=1 ; invariance d'échelle ; rejet des cas dégénérés. Vérification Python indépendante des échelles, pentes, R² et témoins des deux WAV.

**Résultats V0.5.0.** Bol frappé : D≈1,6778 ; bol continu : D≈1,9167. Témoins mélangés : environ 1,999 et 2,001. Les deux valeurs sont inférieures à leurs témoins. Cela décrit les variations d'une enveloppe à 16 échelles finies, pas une preuve d'autosimilarité universelle, de beauté ou d'harmonie.

**Référence.** T. Higuchi, Approach to an irregular time series on the basis of the fractal theory (1988), https://doi.org/10.1016/0167-2789(88)90081-4.
