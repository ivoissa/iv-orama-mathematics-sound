# Géométrie, Fibonacci, nombre d'or et symétrie — V0.3.0

**But.** Tester des régularités géométriques sur des caractéristiques acoustiques déjà observées. Aucune valeur favorable n'est attribuée par construction.

**Fondements.** F₀=0, F₁=1, Fₙ₊₂=Fₙ₊₁+Fₙ. FibonacciModel utilise BigInteger ; les ratios Fₙ₊₁/Fₙ convergent vers φ=(1+√5)/2. GoldenRatioModel expose φ, sa section inverse 1/φ et l'écart logarithmique en cents. SymmetryAnalyzer compare les paires de blocs RMS autour du centre : S=1−Σ|a−b|/Σ(a+b), de 0 à 1. Le bloc central impair est exclu. Sans énergie dans les paires, S est non calculable.

**Paramètres.** Fₙ₊₁/Fₙ pour n=2..12 par défaut ; φ est une référence séparée. Les rapports observés entre pics sont ceux du modèle V0.2.0, ramenés à [1,2]. Distance absolue au plus proche référentiel en cents ; moyenne sur les rapports. Les mêmes 999 simulations log-uniformes (seed 73) sont utilisées pour chaque famille. Pour S, 999 permutations des mêmes RMS complets, afin de conserver leur distribution ; pas de contrôle si bloc constant ou budget dépassé.

**Validation.** BigInteger F100 exact, convergence, identité φ²=φ+1, symétrie parfaite/asymétrique, invariance à l'échelle, silence et reproductibilité. Les deux WAV ne présentent pas une proximité moyenne à φ ou Fibonacci supérieure au témoin choisi. Python indépendant reproduit les distances, permutations et statistiques.

**Limites.** La symétrie des amplitudes ne décrit ni la symétrie fréquentielle ni la beauté. Le score n'est pas OSCI ; la distribution nulle est illustrative, les rapports partagent une référence et ne sont pas indépendants. Ni φ ni Fibonacci ne sont considérés comme des lois de l'harmonie.

**Référence.** Récurrence de Fibonacci, équation φ²−φ−1=0, distance logarithmique en cents ; mesure de symétrie normalisée proposée pour ce projet.
