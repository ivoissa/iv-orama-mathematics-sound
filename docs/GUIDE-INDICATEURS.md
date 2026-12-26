# Guide pédagogique — indicateurs et curseurs

Public : ingénieur, sans formation avancée en mathématiques acoustiques. À chaque modèle : définition simple, unité, effet attendu, indication de fiabilité et limite. Une valeur élevée n'est pas systématiquement meilleure.

| Terme | En termes simples | Exemple ou limite |
|---|---|---|
| Fréquence, Hz | Nombre d'oscillations par seconde | 440 Hz signifie 440 cycles/s. Le pic le plus fort n'est pas toujours la fréquence fondamentale ressentie. |
| FFT / DFT | Décomposition du signal en composantes fréquentielles | FFT = méthode rapide pour calculer la DFT. Une fenêtre de 16 384 points à 48 kHz donne des bins de 2,93 Hz. Un bin est une case de fréquence, pas une fréquence physique exacte. |
| Spectre | Répartition de la puissance selon la fréquence | Un pic fort signale une zone concentrant de la puissance. Le graphe Android ne présente que les pics retenus, non tout le spectre. |
| Partiel / harmonique | Un partiel est une composante ; un harmonique est proche d'un multiple entier d'une fondamentale | 200, 400, 600 Hz se trouvent sur une grille de 200 Hz. Le bol peut contenir des partiels non harmoniques et néanmoins être agréable. |
| Harmonicité H | Fraction de la puissance des pics secondaires compatible avec une grille entière candidate | 0,7 signifie que 70 % de la puissance des candidats hors pic dominant est ajustée. Pas 70 % d'harmonie perçue. |
| Rugosité R | Proxy mathématique d'interférences possibles entre composantes | Certaines composantes voisines créent des battements. Le spectre moyen ne garantit pas la simultanéité. |
| RMS / dBFS | Niveau énergétique numérique moyen, relatif au maximum numérique | RMS n'est pas un sonomètre : le volume entendu dépend du lecteur et du casque. |
| Exponentielle / e | Loi de diminution proportionnelle : amplitude A(t)=A0 exp(-λt) | λ (par seconde) plus grand signifie décroissance plus rapide si le modèle convient. L'application mesure λ, ne rend pas un nouveau son. |
| STFT / flux | FFT répétée à intervalles rapprochés ; flux = variation du spectre entre deux fenêtres | Le flux augmente lors de changements spectraux ; ne juge pas la pertinence musicale. |
| Entropie spectrale | Dispersion de la puissance entre les cases de fréquence | Un spectre étroit a souvent une entropie faible. |
| Rapports / cents / π | Rapport = quotient de fréquences ; cent = unité logarithmique d'écart ; π lie cycle, angle et oscillation | 2:1 correspond à une octave, 100 cents à un demi-ton tempéré ; aucun théorème universel de beauté. |
| φ / Fibonacci / nombres premiers | Familles mathématiques de rapports à tester face à des références aléatoires | Être proche d'une famille n'établit pas une préférence. La zêta réelle est une référence théorique sans score acoustique. |
| Symétrie | Ressemblance entre les niveaux temporels et leur ordre inversé | Un son dont le niveau monte puis redescend de façon similaire peut être plus symétrique sans être plus agréable. |
| Shannon | Incertitude moyenne sur les états de niveau, en bits | États également fréquents = plus d'incertitude. |
| Graphes / Markov | Réseau de passages entre états ; Markov mesure les transitions conditionnelles au niveau actuel | Ne prédit pas une progression d'accords. |
| Higuchi / fractales | Irrégularité mesurée sur plusieurs tailles d'intervalle | Le calcul ne prouve pas une fractale physique. |
| Entropie ordinale / récurrence | Diversité de l'ordre des valeurs et fréquence des états voisins qui reviennent | Décrit la dynamique temporelle, sans conclusion de beauté. |
| Chaos logistique | Exemple mathématique où une règle simple peut engendrer une dynamique sensible aux conditions initiales | Référence abstraite, aucun chaos physique déduit d'un WAV. |
| Ablation | Retirer un critère et recalculer | Sert à estimer l'influence du critère sur le composite, pas sa valeur perceptive. |

## Le seul curseur de la V0.7 : poids de l'harmonicité

Plage 5–95 %. Le complément est le poids de la douceur (1−R). Composite = 100 × (wH + (1−w)(1−R)). À 50 %, les deux critères comptent pareil. À 95 %, H domine le calcul. Ce curseur est un choix de modèle ; le fichier écouté et les mesures brutes restent exactement identiques. Il ne faut pas le présenter comme « plus harmonieux ». L'export JSON garde le profil de référence ; aucun vote n'est calculé par ce curseur.

L'indice est refusé si moins de 80 % de puissance non DC couverte, moins de 1 % de puissance non DC parmi les pics secondaires, fenêtre trop courte ou donnée manquante. Les choix restent exploratoires. Les autres paramètres d'analyse ne sont pas encore des curseurs dans cette version. OSCI validé : indisponible. OSPI : dimensions subjectives collectées séparément, sans note inventée ni agrégation prématurée.
