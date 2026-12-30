# Dictionnaire IV-ORAMA Sound — 0.15.1

173 entrées : définitions, acronymes, symboles et termes des écrans et de la documentation. Les définitions existantes dans l’application restent en place.

### A/B — comparaison

Écouter deux sons dans des conditions comparables, afin d'exprimer une préférence ou une différence. Ne pas confondre préférence et mesure.

### AAC — Advanced Audio Coding

Codec audio avec pertes, souvent contenu dans un fichier M4A. La compression peut modifier les mesures.

### Ablation

Retirer un critère d'un modèle et recalculer son résultat pour mesurer l'influence de ce critère.

### Accord

Combinaison de plusieurs notes ; l'application suggère un accord d'après les classes de hauteurs, sans transcription exhaustive.

### ADSR — Attack, Decay, Sustain, Release

Modèle d'enveloppe en quatre phases : attaque, décroissance, maintien, relâchement. Toutes ne sont pas réglables séparément dans ORAMA.

### Aliasing — repliement spectral

Une composante au-delà de la fréquence de Nyquist peut se retrouver à une fréquence parasite dans le signal échantillonné.

### Aluminium

Matériau par défaut du modèle de plaque ; les paramètres mécaniques sont théoriques, non mesurés sur une plaque réelle.

### Amortissement γ (gamma)

Dans x″+2γx′+ω₀²x=0, γ règle la décroissance de l'amplitude sous-amortie en exp(−γt) ; l'énergie moyenne décroît approximativement comme exp(−2γt). Unité s⁻¹.

### Amplitude

Valeur du déplacement ou du signal ; une forte amplitude ne correspond pas nécessairement à un fort volume perçu.

### Antinœud (ventre)

Zone où le déplacement d'un mode stationnaire a une amplitude maximale.

### API — Application Programming Interface

Interface logicielle ; l'API Android est aussi le niveau de plateforme ciblé.

### APK — Android Package Kit

Fichier installable d'une application Android.

### Attaque

Début du son ; durée de montée de son amplitude, en général en millisecondes.

### Autocorrélation

Comparaison d'un signal avec une copie décalée de lui-même ; sert à détecter une période ou une cadence.

### Autosimilarité

Ressemblance de structures à plusieurs échelles. Une construction finie ne démontre pas une fractale infinie.

### Bandes latérales

Fréquences supplémentaires autour de la porteuse dues à une modulation, notamment à la FM.

### Battements

Variations périodiques de niveau résultant de deux fréquences voisines ; leur cadence vaut leur différence en Hz.

### Bin FFT

Case fréquentielle d'indice entier k ; fréquence k·Fs/N, pas nécessairement la fréquence physique exacte.

### Bit

Unité binaire d'information. Une entropie en bits utilise un logarithme en base 2.

### BPM — Beats Per Minute

Battements par minute, unité du tempo ; 120 BPM correspond à deux battements par seconde.

### Canal

Piste d'échantillons audio ; mono = un canal, stéréo = deux canaux.

### Cent

Unité logarithmique d'intervalle musical : 100 cents = un demi-ton tempéré, 1200 cents = une octave.

### Chaos logistique

Référence de dynamique non linéaire xₙ₊₁=r xₙ(1−xₙ). Ne prouve pas qu'un WAV est chaotique.

### Chaîne de Markov

Modèle dans lequel l'état suivant dépend de l'état actuel selon des probabilités de transition. Ici une marche sur une gamme ou des niveaux d'amplitude.

### Chladni — figure de

Motif des lignes nodales d'une plaque vibrante. Le sable peut s'y accumuler ; ORAMA calcule une forme théorique, pas les grains.

### Classe de hauteur

Notes équivalentes modulo l'octave ; par exemple tous les Do. Douze classes en tempérament égal.

### Codec

Procédé d'encodage/décodage audio. Certains perdent de l'information, d'autres sont sans perte.

### Composite exploratoire

Indice combinant harmonicité et inverse de rugosité selon des poids ; aucune validation comme score esthétique.

### Consonance

Sensation de compatibilité entre sons, dépendante de la perception et du contexte ; différente de l'harmonicité mesurée.

### Convolution

Somme pondérée des copies retardées d'un signal par une réponse impulsionnelle. Modélise notamment des échos.

### Corrélation

Mesure de ressemblance entre deux séries. Une corrélation élevée pour une période est un indice, pas une certitude de note.

### Couverture des pics

Part de puissance spectrale représentée par les pics candidats ; une couverture trop faible rend certains indices indéterminés.

### Coût — fonction objectif

Erreur que l'optimiseur minimise. Ici écart RMS au carré + 0,25 × écart du rapport final au carré ; ne mesure pas la beauté.

### Crête — pic temporel

Maximum de la valeur absolue des échantillons ; différent d'un pic spectral à une fréquence donnée.

### CSV — Comma-Separated Values

Format textuel de données tabulaires, exploitable par un tableur.

### Curseur temporel

Repère de la tranche spectrale sélectionnée, manuellement ou selon la position du lecteur ; il ne modifie pas le son.

### Cycle

Une oscillation complète. Une période T correspond à 1/f seconde.

### Cymatique

Étude ou visualisation des motifs liés aux vibrations d'un milieu. Ici les figures sont calculées pour une plaque idéale.

### dB SPL — Sound Pressure Level

Niveau de pression sonore en décibels ; nécessite une mesure physique calibrée, non fournie par ORAMA.

### dB — décibel

Rapport logarithmique : 20 log₁₀ d'un rapport d'amplitudes ou 10 log₁₀ d'un rapport de puissances.

### dBFS — decibels relative to Full Scale

Niveau rapporté à la pleine échelle numérique ; 0 dBFS = amplitude de référence maximale, pas une mesure de pression acoustique.

### DC — Direct Current

Composante constante, fréquence 0 Hz, correspondant à la moyenne du signal. Exclue de certaines mesures de puissance.

### Demi-ton

Intervalle d'un douzième d'octave en tempérament égal, rapport 2^(1/12).

### DFT — Discrete Fourier Transform

Transformée de Fourier discrète : décomposition d'un bloc fini en coefficients complexes de fréquence, amplitude et phase.

### Dimension de Higuchi

Estimateur d'irrégularité d'une courbe sur plusieurs échelles. N'établit pas à lui seul une fractalité physique.

### Douceur (proxy)

Complément 1−R de la rugosité normalisée, utilisé dans le composite ; pas un jugement perceptif.

### DRM — Digital Rights Management

Protection des contenus numériques ; non prise en charge.

### Décodage

Conversion des données encodées en échantillons PCM ; ne restitue pas les informations perdues par un codec avec pertes.

### Décroissance exponentielle λ (lambda)

Loi A(t)=A₀exp(−λt). λ en s⁻¹ ; plus élevé signifie une diminution plus rapide si le modèle convient.

### Entropie de Shannon

Incertitude moyenne −Σp log₂p, en bits, selon la distribution des états.

### Entropie ordinale

Diversité des ordres locaux des valeurs successives ; décrit la structure temporelle.

### Entropie spectrale

Dispersion de la puissance spectrale entre les bins ; faible pour un spectre concentré. Pas un indice esthétique.

### Enveloppe

Variation lente de l'amplitude d'un son au cours du temps.

### Erreur quadratique

Carré de l'écart entre mesure et cible ; pénalise davantage les grands écarts.

### Excitation continue

Force appliquée pendant la durée du son ; peut entretenir un mouvement malgré les pertes.

### Exp — exponentielle / e

Fonction e^x avec e ≈ 2,71828 ; utilisée pour modéliser la décroissance, les enveloppes.

### Fenêtre (analyse)

Bloc d'échantillons choisi pour le calcul spectral ; sa durée conditionne la résolution réelle.

### Fenêtre de Hann

Pondération douce près des bords d'un bloc, limitant la fuite spectrale au prix d'un élargissement des pics.

### Fenêtre rectangulaire

Bloc non pondéré ; l'atelier Fourier conserve ses coefficients et peut le reconstruire exactement numériquement.

### FFT — Fast Fourier Transform

Algorithme rapide de calcul de la DFT ; révèle les fréquences et leurs coefficients.

### Fibonacci

Suite 0, 1, 1, 2, 3, 5, 8… ; chaque terme est la somme des deux précédents. Rapports explorés sans preuve de beauté.

### FIR — Finite Impulse Response

Réponse impulsionnelle de durée finie ; filtre réalisable par convolution.

### FLAC — Free Lossless Audio Codec

Compression audio sans perte ; le PCM décodé conserve l'information audio encodée, sous réserve de la conversion de format.

### Flux spectral

Variation du contenu fréquentiel entre fenêtres successives actives.

### FM — Frequency Modulation

Modulation de fréquence ; formule de synthèse par modulation sinusoïdale de phase, engendrant des bandes latérales.

### Fondamentale f₀

Fréquence de répétition ou candidate à la hauteur du son ; le pic le plus fort peut être ailleurs.

### Fourier inverse — IFFT

Transformée inverse permettant de recombiner les coefficients complexes et de reconstruire les échantillons.

### Fractale / motif fractal

Structure présentant de l'autosimilarité ; ici motif récursif fini généré à partir d'une règle, pas une preuve de fractalité.

### Fréquence d'excitation

Fréquence de la force appliquée au système, distincte en général de sa fréquence propre.

### Fréquence f

Nombre de cycles par seconde, en Hz.

### Fréquence propre

Fréquence d'un mode naturel du système mécanique. Elle dépend du matériau, de la géométrie et des fixations.

### Fuite spectrale

Étalement d'une fréquence sur plusieurs bins lorsqu'elle n'est pas exactement alignée ou quand le bloc est tronqué.

### Gain

Facteur multiplicatif d'amplitude ; 100 % préserve, 0 % annule, 200 % double.

### Gain de protection PCM

Facteur appliqué pour prévenir une surcharge numérique. 100 % signifie aucune réduction.

### Gamme

Ensemble ordonné de hauteurs, par exemple les degrés d'une gamme majeure.

### Graine (seed)

Valeur initiale d'un générateur pseudo-aléatoire ; à paramètres identiques, permet de reproduire la même marche.

### Graphe

Ensemble de sommets (états) et d'arêtes (transitions) ; ici niveaux ou degrés de gamme.

### Harmonicité hors pic dominant

Part de la puissance des pics secondaires compatibles avec une grille de multiples entiers candidate ; ne mesure pas la consonance ressentie.

### Harmonique

Composante à un multiple entier de la fondamentale (f₀, 2f₀, 3f₀…).

### Hauteur (pitch)

Perception grave/aiguë ou estimation de la fréquence de répétition ; peut être ambiguë.

### Histogramme de hauteurs

Distribution des contributions par classe de hauteur, utilisée pour suggérer accord et tonalité.

### Hop — pas temporel STFT

Nombre d'échantillons entre deux fenêtres successives ; règle la cadence de mise à jour spectrale.

### Hz — hertz

Unité de fréquence : un cycle par seconde ; kHz = 1000 Hz.

### IA — intelligence artificielle

Les bols de référence furent générés par IA ; le moteur de simulation ORAMA utilise des calculs déterministes, non un modèle neuronal.

### Indice FM

Intensité de la modulation de phase sinusoïdale ; plus élevé, davantage de bandes latérales importantes.

### Inharmonique

Partiel dont la fréquence n'est pas un multiple entier de la fondamentale.

### Interpolation spectrale

Estimation d'un pic entre les centres des bins, par exemple à partir de trois valeurs voisines.

### Isotrope

Matériau dont les propriétés mécaniques sont supposées identiques dans toutes les directions.

### JDK — Java Development Kit

Kit de développement Java utilisé pour compiler et exécuter le moteur.

### JSON — JavaScript Object Notation

Format textuel structuré des rapports exportés.

### Ligne nodale / nœud

Ensemble des points dont le déplacement est nul dans une forme propre.

### M4A

Conteneur audio MPEG-4, souvent AAC ; c'est le codec réel qui détermine la prise en charge.

### Maillage 3D

Grille de points et de faces représentant une surface calculée ; la hauteur affichée est amplifiée et normalisée, non mesurée.

### Masse volumique ρ (rho)

Masse par unité de volume, kg/m³ ; paramètre du modèle de plaque.

### Mode propre (m,n)

Forme spatiale et fréquence naturelles ; m,n indiquent les nombres de demi-ondes dans chaque direction pour la plaque simplement appuyée.

### Modes dégénérés

Formes indépendantes partageant la même fréquence propre. Sur un carré, (m,n) et (n,m) sont distincts si m≠n ; si m=n ils sont identiques.

### Modulation

Variation d'un paramètre d'une oscillation, par exemple amplitude, fréquence ou phase.

### Module de Young E

Mesure de rigidité élastique du matériau, en pascals (Pa).

### Mono / stéréo

Un / deux canaux audio.

### Monophonique / polyphonique

Une hauteur principale à la fois / plusieurs hauteurs simultanées ; estimation monophonique moins fiable sur le second cas.

### MP3 — MPEG Audio Layer III

Codec audio avec pertes. Le PCM décodé peut différer du WAV original.

### ms — milliseconde

Mille fois plus petite que la seconde ; 1000 ms = 1 s.

### N — taille FFT

Nombre de points utilisés pour la DFT ; l'espacement des bins vaut Fs/N.

### Nombre d'or φ (phi)

(1+√5)/2 ≈ 1,618 ; limite du rapport de termes Fibonacci consécutifs, référence expérimentale.

### Nombre premier

Entier naturel supérieur à 1 n'ayant que deux diviseurs positifs ; utilisé pour des familles de rapports.

### Note musicale

Nom discret associé à une hauteur dans un système d'accordage ; La4 est conventionnellement 440 Hz dans l'application.

### Nyquist — fréquence de

Fs/2 ; borne fréquentielle du signal échantillonné. Les fréquences au-dessus peuvent se replier.

### Octave

Intervalle de rapport fréquentiel 2:1, soit 1200 cents.

### Ogg

Conteneur de flux audio, par exemple Vorbis ou Opus.

### Optimisation multicritère

Recherche d'un compromis tenant compte de plusieurs objectifs ; ici RMS et rapport final, avec un coût pondéré.

### Opus

Codec audio avec pertes conçu pour voix et musique.

### OSCI — ORAMA Sound Coherence Index

Indice structurel expérimental envisagé dans la spécification ; aucune mesure objective de consonance ou beauté validée.

### Oscillateur libre

Système qui évolue sans force externe après son état initial ; peut être amorti.

### Oscillateur modal

Oscillateur associé à une composante vibratoire indépendante ; somme pondérée de plusieurs modes pour synthétiser un timbre.

### OSPI — ORAMA Sound Perception Index

Évaluation subjective par les auditeurs ; les préférences sont recueillies séparément, sans score global validé.

### Partiel

Composante d'un son, harmonique ou inharmonique.

### PCM — Pulse Code Modulation

Représentation numérique audio par échantillons ; PCM16 utilise 16 bits signés par échantillon.

### Pente d'amplitude

Exposant p de la loi 1/rang^p, qui réduit les amplitudes des composantes de rang élevé.

### Phase

Angle de départ relatif d'une sinusoïde, en degrés ou radians ; influe sur la forme d'onde et la reconstruction.

### Pi — π

Constante ≈ 3,14159 ; intervient dans 2πf, les angles et les formes modales.

### Pic spectral

Maximum local d'amplitude ou de puissance dans le spectre ; différents bins voisins peuvent appartenir à un même pic.

### Plaque simplement appuyée

Modèle idéal dont les bords ont un déplacement nul, contrairement à des bords libres ou encastrés.

### Poids (pondération)

Importance relative d'un critère dans une combinaison ; le complément d'un poids à 100 % est attribué au second.

### Poisson ν (nu)

Coefficient sans unité décrivant la contraction transversale d'un matériau lorsqu'il est allongé.

### Porteuse / modulatrice

Fréquence centrale de la FM / oscillation qui module sa phase ou sa fréquence.

### Position relative

Emplacement d'une fenêtre dans le fichier, de 0 à 100 % des départs possibles.

### Puissance non DC

Puissance spectrale excluant la composante de fréquence nulle.

### Pythagore — rapports rationnels

Intervalles fondés sur des quotients d'entiers, par exemple 3:2 pour une quinte ; pas une règle universelle de beauté.

### Période T

Durée d'un cycle, T=1/f.

### Rapport de fréquences

Quotient de deux fréquences ; détermine un intervalle indépendamment de la hauteur absolue.

### Rapport final RMS

RMS du dernier quart divisé par le RMS du signal complet dans l'optimisation ; proche de zéro si la fin est faible.

### Recherche sur grille

Évaluer un ensemble fini de valeurs de paramètres puis retenir le meilleur coût rencontré ; ne garantit pas l'optimum continu.

### Reconstruction par chevauchement

Recombinaison pondérée de blocs superposés ; évite des coupures brutales et conserve l'identité sans édition dans ORAMA.

### Relâchement

Diminution de l'amplitude à la fin du son.

### RK4 — Runge-Kutta d'ordre 4

Méthode numérique intégrant une équation différentielle par quatre évaluations pondérées à chaque pas.

### RMS — Root Mean Square

Racine de la moyenne des carrés du signal ; niveau efficace. Un sinus d'amplitude 0,5 a un RMS d'environ 0,354.

### Rugosité (proxy)

Indicateur d'interférences possibles entre composantes voisines ; ne mesure pas directement une sensation subjective.

### Récurrence

Retours à des états proches dans une série temporelle.

### Réponse impulsionnelle

Réponse d'un système à une impulsion idéale ; permet de calculer sa réponse à d'autres signaux par convolution.

### Résolution fréquentielle / largeur des bins

Espacement Fs/N, différent de la capacité physique à séparer deux fréquences proches.

### Résonance

Amplification d'une réponse forcée près d'une fréquence naturelle ; dépend de l'amortissement et du couplage.

### Réverbération

Multiples réflexions d'un son dans un espace ; le simple écho de la 0.15 n'est pas une réverbération mesurée de salle.

### SDK — Software Development Kit

Outils et API de développement Android, nécessaires pour construire l'APK.

### SHA-256 — Secure Hash Algorithm 256

Empreinte cryptographique de 256 bits identifiant les octets d'un fichier ; deux encodages différents peuvent avoir des hashes différents même si proches à l'écoute.

### Signal numérique

Suite discrète d'échantillons, représentation informatique du son.

### Sinusoïde

Oscillation de forme A sin(2πft+φ) ; brique élémentaire de la synthèse additive.

### Spectre

Répartition de l'amplitude ou de la puissance en fonction de la fréquence.

### Spectre moyenné

Moyenne des spectres de plusieurs fenêtres ; perd l'ordre temporel et n'est pas une représentation phase-exacte du fichier entier.

### Spectrogramme

Carte temps-fréquence ; couleur représentant le niveau spectral de chaque cellule.

### STFT — Short-Time Fourier Transform

Transformée de Fourier à court terme ; succession de FFT locales pour suivre le temps et la fréquence.

### Superposition

Addition de plusieurs solutions/modèles pondérés ; valable pour les modèles linéaires considérés ici.

### Symétrie

Ressemblance entre une structure et son image ou ordre inversé ; dans l'analyse ORAMA, ressemblance des enveloppes temporelles.

### Synthèse additive

Création d'un son par addition de composantes sinusoïdales et d'une enveloppe.

### Synthèse modale

Création d'un son par combinaison de modes amortis ; ne reproduit pas forcément un instrument réel.

### Taux d'échantillonnage

Voir échantillonnage Fs.

### Tempo

Cadence des battements musicaux en BPM ; une estimation peut confondre moitié et double du tempo.

### Timbre

Caractéristique sonore distinguant deux sons de même hauteur et niveau, liée au spectre et à sa dynamique.

### Tonalité

Centre tonal et mode (majeur/mineur) suggérés par les classes de hauteurs ; estimation non certaine.

### Tranche spectrale (waterfall)

Un spectre local affiché dans une cascade 3D. Le regroupement graphique peut retenir le maximum des niveaux de plusieurs fenêtres ou bins et non leur moyenne.

### Transition

Passage d'un état à un autre dans un graphe ou une chaîne de Markov.

### Trémolo

Variation périodique de l'amplitude du son, contrairement à une variation de hauteur.

### Vorbis

Codec audio avec pertes, souvent associé au conteneur Ogg.

### WAV / WAVE — Waveform Audio File Format

Conteneur audio ; ORAMA importe le WAV PCM16 mono/stéréo dans les limites documentées.

### Zéro-padding

Ajout de zéros pour atteindre la taille de FFT. Raffine la grille fréquentielle mais n'ajoute pas d'information au signal.

### Zêta (ζ) de Riemann

Fonction mathématique liée aux nombres premiers ; dans ORAMA référence théorique, aucun score acoustique validé.

### Échantillon

Valeur numérique instantanée du signal.

### Échantillonnage Fs

Nombre d'échantillons par seconde ; 24 kHz = 24 000 échantillons/s.

### Écho

Répétition retardée et atténuée du signal ; exemple simple de convolution.

### Écrêtage — clipping

Déformation due au dépassement de la plage numérique ou matérielle ; à distinguer du gain de protection appliqué avant export.

### Énergie numérique

Grandeur proportionnelle à la somme des carrés des échantillons. Ne constitue pas une énergie mécanique étalonnée en joules.

### Équation différentielle

Équation reliant une fonction à ses dérivées, par exemple déplacement, vitesse et accélération ; permet de modéliser l'évolution physique.

### Évolution 3D temps-fréquence-niveau

Vue en cascade de spectres STFT successifs : profondeur = temps, largeur = fréquence, hauteur = niveau spectral numérique. Elle représente le signal analysé, pas le mouvement réel d'une plaque.

### ω₀ — pulsation propre

2πf₀, fréquence angulaire en rad/s utilisée dans l'équation différentielle.

