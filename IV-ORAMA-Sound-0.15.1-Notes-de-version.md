# IV-ORAMA Sound 0.15.1 — corrections après recette Fold 5

## Retour utilisateur
À 3466 Hz, le modèle de plaque choisit (8,8), 3453,63 Hz. Les 64 lobes et les lignes nodales sont cohérents avec la plaque carrée simplement appuyée. Ce modèle ne reproduit pas les figures expérimentales de toutes les plaques. Le mélange (8,8)+(8,8) n'est pas une combinaison de deux modes indépendants. L'ancien affichage multipliait artificiellement le relief par (1−0,54)/(1+0,54) et l'animation pouvait présenter un instant presque plat. La 0.15.1 ignore le mélange diagonal dans la visualisation et propose le relief signé à amplitude maximale, en surface colorée ; l'animation ralentie est facultative. Ce n'est pas une simulation de grains de sable, de plaque à bords libres, ni un déplacement physique calibré. Les autres paramètres et la solution analytique restent inchangés.

## Atelier Fourier
Après « Décomposer la fenêtre (FFT) », la page comporte le spectre local amplitude/fréquence (0–2 kHz ou toute la bande), la référence (IFFT sans édition), quatre sinusoïdes dominantes séparées, une sinusoïde du bin sélectionné, leur somme partielle (quatre composantes) et la reconstruction complète superposée à la référence. Les courbes utilisent les coefficients réels de la fenêtre sélectionnée ; phase et gain appliqués sont pris en compte. Les composantes individuelles sont ajustées à leur propre échelle verticale pour la lisibilité ; les amplitudes numériques sont indiquées. Les trois courbes de référence, somme et fusion partagent la même échelle. Zoom 5 à 100 ms. Quand la densité d'échantillons dépasse la résolution horizontale, l'enveloppe min/max est tracée. Il ne s'agit pas de séparer les instruments : plusieurs bins peuvent décrire un seul pic physique, notamment le sinus de 250 Hz qui tombe entre deux bins. Une somme partielle peut ne pas ressembler exactement au signal. La fusion complète, sans édition, reproduit numériquement la fenêtre, y compris les composantes DC/Nyquist. Les anciennes commandes d'écoute, modification, export et reconstruction entière sont conservées.

## Évolution réelle 3D du son
La visualisation de la plaque n'est pas le son lui-même. Une deuxième vue, « Évolution 3D du son », représente les spectres STFT calculés à partir du canal sélectionné ou du WAV brut généré sur le téléphone. Axes : fréquence (largeur), temps (profondeur), amplitude en dBFS (hauteur −85 à 0). Le rendu conserve les maxima par groupe de cellules (jusqu'à 55 tranches × 110 bandes). Le choix 0–2 kHz ou bande entière et le curseur permettent de parcourir la cascade. Le curseur jaune suit la position du lecteur lors d'une écoute depuis la vue, en temps relatif à l'extrait. Le repère temporel représente les instants de départ des fenêtres FFT, pas chaque cycle acoustique.

Recette complémentaire : générer un oscillateur amorti (440 Hz), vérifier une crête qui décroît dans le temps ; comparer avec une excitation continue, puis une synthèse FM (plusieurs crêtes), et un motif Markov ou fractal (changements de hauteur). Écouter le WAV brut avec le curseur synchronisé ; déplacer le curseur manuellement. Pour un extrait importé, écouter le fichier source et vérifier qu'en dehors de l'extrait le repère reste à ses extrémités. Ce rendu est une visualisation spectrale, pas une reconstruction 3D d'une onde dans l'espace.

## Dictionnaire
Accessible dans les pages du laboratoire (hors vote à l'aveugle), recherche insensible aux accents et à la casse. 173 entrées et acronymes. Document identique dans docs/DICTIONNAIRE.md des deux distributions. Les textes explicatifs déjà affichés ont été conservés : le dictionnaire ajoute les précisions, notamment la distinction entre amortissement d'amplitude γ et décroissance approximative d'énergie 2γ.

## Optimisation
La carte n'accumule plus les résultats successifs : elle affiche le dernier calcul. L'algorithme de recherche est inchangé.

## Recette supplémentaire sur Fold 5
1. Ouvrir le dictionnaire depuis l'accueil, chercher FFT, Chladni, RMS, OSCI, gamma ; vérifier que la fermeture retrouve exactement l'atelier en cours et les définitions historiques.
2. Charger le WAV 250 Hz. Atelier Fourier > Décomposer la fenêtre. Un pic vers 250 Hz ; vérifier le spectre, les composantes et la fusion ; 250,32 Hz est un bin à 44,1 kHz / 16384 points.
3. Sélectionner le bin dominant et appliquer un gain à 0 %. La courbe de la composante sélectionnée devient plate, la fusion change ; la référence reste identique. Remettre les réglages à zéro : la fusion coïncide avec la référence.
4. Synthèse mathématique : choisir une somme de trois harmoniques originales à 250, 500 et 750 Hz. Analyser et observer les trois zones spectrales ; les quatre bins dominants peuvent comprendre une fuite spectrale et ne représentent pas nécessairement quatre sinusoïdes physiques.
5. Alterner zoom 5/20/100 ms et affichage de bande : graphes et légendes lisibles sur écran plié/déplié.
6. Plaque 3466 Hz : (8,8), 3453,63 Hz, motif 8×8. Régler le mélange vers −0,54 puis recalculer : aucun changement de forme et indication du mode diagonal. Activer/désactiver l'animation ; vérifier le relief statique.
7. Plaque avec m≠n : changer le mélange et recalculer ; la forme et les lignes nodales doivent changer. La fréquence propre reste celle du mode sélectionné.
8. Répéter trois fois l'optimisation : un seul résultat demeure, correspondant au dernier calcul.
9. Refaire imports WAV/MP3 et export/reconstruction du canal entier.

## Limites de validation
Le moteur Java est testé séparément dans les deux distributions, cible Java 17 avec JDK 21. Les API Android et l'ergonomie matérielle ne peuvent pas être testées ici avec le SDK ; le code des vues fait l'objet d'un contrôle syntaxique. La 0.15.1 reste une candidate destinée à la recette. Les modèles scientifiques déjà déclarés non validés perceptivement demeurent non validés.

## Résultats effectivement obtenus dans les deux distributions
- 178/178 contrôles historiques du moteur.
- 47/47 contrôles du laboratoire.
- 57/57 contrôles scientifiques (dont 11 nouveaux : composante visuelle contre inverse isolée, gain nul, fusion de trois sinusoïdes, fréquence 3453,63 Hz, mélange diagonal, maintien du pic STFT, changement 375→750 Hz, silence, limites de grille).
- Total 282/282 dans chacune des distributions.
- Contrôle syntaxique des 7 fichiers Java Android : réussi. Le SDK Android n'est pas installé ici ; compilation Gradle et rendu/lecture sur le Fold 5 à confirmer.
- 57 expressions explicatives historiques retrouvées sans modification, 173 entrées de dictionnaire, documentation et sources communes vérifiées.
