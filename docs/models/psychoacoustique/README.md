# Indicateurs psychoacoustiques exploratoires — V0.4.0

**But.** Rapprocher l'analyse de propriétés acoustiques associées à la consonance, sans mesurer la beauté.

**Harmonicité.** HarmonicityAnalyzer cherche une grille régulière candidate f0 parmi les pics observés divisés par 1..16 (50–2000 Hz par défaut). Un pic est associé au multiple entier le plus proche, avec une tolérance d'un bin ou 20 cents (convertis en écart fréquentiel supérieur), plafonnée à f0/4. Un seul pic par multiple, au moins deux multiples distincts. Maximiser la puissance totale correspondante ; à égalité, davantage de multiples puis grille plus haute. Fournit la fraction de puissance des bandes sélectionnées ajustée, la couverture spectrale globale et la fraction ajustée hors pic principal. La grille n'est pas une fondamentale mesurée.

**Rugosité.** Pour deux fréquences, x=0,24|f2−f1|/(0,0207 min(f1,f2)+18,96). Noyau de type Sethares : exp(−3,5x)−exp(−5,75x). Normalisé à son maximum et moyenné avec poids racine des puissances locales multipliées : proxy ORAMA non calibré. Les bandes ±2 bins des pics retenus sont disjointes. La moyenne peut masquer les différences d'énergie et de temporalité.

**Battements.** Paires de fréquences séparées de 2 bins au minimum et 20 Hz au maximum. Ce sont des candidats, pas des battements réellement observés dans le temps. **Équilibre** : centroïde et dispersion pondérés des bandes retenues, pas du spectre entier.

**Validation.** Grille exacte, absence de grille et couverture hors pic principal ; noyau unisson=0, maximum=1, symétrie et bornes ; candidats de battements et centroïde vérifiés. Python reproduit les calculs des deux WAV.

**Limites.** Spectre moyen, pas de simultanéité prouvée, pas de fondamentale identifiée, cinq pics par défaut, pas de calibration psychoacoustique, pas de note de qualité. Les tests ne valident pas la préférence d'écoute.

**Références :** W. A. Sethares, Local Consonance and the Relationship Between Timbre and Scale (1993), https://sethares.engr.wisc.edu/papers/consance.html ; paramétrisation numérique : https://pmc.ncbi.nlm.nih.gov/articles/PMC7515022/ ; Harrison et Pearce, Simultaneous consonance in music perception and composition (2020), https://pubmed.ncbi.nlm.nih.gov/31868392/.
