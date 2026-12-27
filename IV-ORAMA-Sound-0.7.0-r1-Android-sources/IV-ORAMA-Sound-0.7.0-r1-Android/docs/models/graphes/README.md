# Graphes de transitions — V0.4.0

**But.** Représenter les transitions observées entre quatre niveaux RMS, sans inventer des états ni extrapoler des transitions musicales.

**Mathématiques.** G=(V,E), arête orientée i→j de poids égal au nombre de transitions adjacentes observées. Les boucles i→i sont conservées. Calcul du nombre d'états visités, arêtes distinctes, boucles, composantes fortement connexes et accessibilité par fermeture transitive. Densité = arêtes distinctes / (états visités)², boucles incluses. Accessibilité = paires ordonnées distinctes atteignables / paires ordonnées entre états visités.

**Code.** TransitionGraph dans orama-sound-entropy. Entrée : suite d'entiers de 0 à K−1 ; K≤64. Les matrices sont copiées pour empêcher une modification extérieure. Les états non observés ne sont pas inclus dans les composantes. Pas de score d'accessibilité avec moins de deux états.

**Validation.** Chemin orienté, cycle, boucles, connectivité et copie défensive vérifiés. Les deux WAV utilisent 4 états ; 11 arêtes observées pour le frappé, 10 pour le continu. Chacun a une composante fortement connexe au niveau de cette représentation. Matrices et accessibilité vérifiées en Python.

**Limites.** La connectivité du graphe ne signifie pas qu'un son est harmonieux. Un graphe dense peut représenter un signal désordonné. Le nombre d'arêtes dépend de la discrétisation, de la fenêtre, des observations et de leur durée. Pas de graphe d'accords, de mélodie ou de génération musicale.

**Référence.** Graphe dirigé pondéré et fermeture transitive de Warshall.
