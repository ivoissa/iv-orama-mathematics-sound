# Hybride ORAMA — prototype V0.6

**But.** Tester si deux descripteurs acoustiques complémentaires peuvent contribuer à un futur OSCI. Ce composite n'est ni l'OSCI validé ni une mesure de beauté.

**Calcul.** H = fraction de puissance ajustée à une grille entière, parmi les candidats hors pic dominant ; R = proxy de rugosité agrégé, de 0 à 1. Le composite exploratoire C = 100 × (wH + (1−w)(1−R)). Par défaut w = 0,5. Le détail des contributions, l'ablation renormalisée (H seul ou 1−R seul) et les bornes exactes de C pour tous les poids convexes sont publiés. Les deux critères doivent être disponibles : aucune renormalisation ni substitution en cas de donnée manquante. Les bornes ne sont pas un intervalle de confiance.

**Garde-fous.** Fenêtre entière, couverture des pics ≥ 80 % de la puissance non DC, puissance des candidats hors pic dominant ≥ 1 % de cette même puissance totale. Ce sont des choix d'ingénierie provisoires, pas des seuils psychoacoustiques. Le profil de sensibilité relâche uniquement le seuil secondaire à 0,1 %. Les valeurs brutes restent présentes même si le composite est refusé. Un son pur n'est pas jugé mauvais : le composite n'est pas défini dans ce cas.

**Comparaison.** Le moteur Java distingue dominance des deux critères, identité, dépendance au poids avec poids de bascule, ou non-comparabilité (profil différent ou données manquantes). Les configurations amont des descripteurs doivent aussi être identiques (responsabilité de l’appelant de cette API numérique). Une dominance du composite ne prédit pas une préférence humaine.

**Validation.** Tests numériques aux bornes, cas de refus, ablation, poids de bascule, comparaison, deux WAV conservés et vérification Python indépendante. Pas de calibration perceptive. Voir le [protocole d'écoute](../../PROTOCOLE-ECOUTE.md).

**Limites.** Le modèle utilise le spectre moyenné : deux pics ne sont pas nécessairement simultanément audibles, ni des modes physiques indépendants. H et R sont susceptibles d'être corrélés ; le choix de poids égaux n'établit pas leur indépendance. Les autres modèles (phi, Fibonacci, nombres premiers, zêta, entropie, fractales, etc.) restent disponibles séparément sans sens préférentiel imposé. L'OSCI demeure null jusqu'à validation indépendante.
