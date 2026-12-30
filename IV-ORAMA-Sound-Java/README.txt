# IV-ORAMA Sound Lab — 0.15.1 candidat

**Correctif 0.15.1 :** voir [notes de version et recette supplémentaire](docs/NOTES-V0.15.1.md) et [dictionnaire (173 termes)](docs/DICTIONNAIRE.md). Dans Android : dictionnaire consultable, visualisation de la décomposition et fusion Fourier, relief 3D statique et animation facultative, plus cascade 3D du spectre réel en fonction du temps. Les textes de la 0.15.0 sont conservés ci-dessous.

## Comprendre, mesurer, générer et visualiser le son

IV-ORAMA Sound est un laboratoire de recherche acoustique et musicale déterministe en Java 17. Il vise à explorer les relations entre des propriétés mathématiques et physiques du signal et l'appréciation humaine. Il ne s'agit pas d'un générateur IA apprenant des chansons, ni d'un appareil de mesure de pression acoustique. Les résultats perceptifs ne sont pas déductibles d'un seul indice.

Deux distributions autonomes : Java (CLI, Maven ou compilation hors ligne) et Android (interface native Java). Le moteur commun est livré en sources dans chacune. La version est un **candidat de validation**, pas une certification Android : le SDK Android et un téléphone ne sont pas disponibles dans l'environnement de validation.

## 1. Démarrage Android sur Windows
1. Dézipper l'archive Android dans un dossier neuf (ne pas écraser la 0.9).
2. Android Studio : File > Open > sélectionner le dossier qui contient settings.gradle et app.
3. Vérifier JDK 17+ (JDK intégré compatible avec AGP), Android SDK API 35. Le projet utilise AGP 8.7.3, Gradle 8.9, Java 17, minSdk 34 et targetSdk 35. Si nécessaire, installer Gradle 8.9 ou générer un wrapper via `gradle wrapper --gradle-version 8.9` depuis la racine. Le wrapper n'est pas livré.
4. Synchroniser Gradle, puis Build > Make Project. Pour construire l'APK : Build > Generate App Bundles or APKs > Generate APKs, ou en terminal `gradle :app:assembleDebug` (si Gradle est disponible). Le résultat standard est app/build/outputs/apk/debug/app-debug.apk.
5. Connecter le Fold 5 avec le débogage USB actif, autoriser le PC, choisir le téléphone dans Android Studio et lancer app. Android 14 minimum. Utiliser un casque à niveau modéré ou le haut-parleur.

## 2. Premier parcours
- Dans Son 1, charger WAV de test (250 Hz). Dans Son 2, charger MP3 de test (250 Hz). Écouter les deux. Vérifier les fréquences proches de 250 Hz et la provenance MP3 dans le JSON.
- Charger les deux bols tibétains intégrés (frappé/continu, sons de référence générés auparavant). Comparer leur enveloppe, leurs pics, leur contenu spectral. Les originaux ne sont pas modifiés.
- Importer ses propres fichiers WAV PCM16, MP3, FLAC, AAC/M4A ou Ogg Vorbis/Opus. La prise en charge Android dépend du codec natif disponible. Pas de DRM. Les autres codecs sont refusés.
- Limites actuelles : WAV mono/stéréo 8–48 kHz, 16 Mio et 60 s ; encodés 64 Mio maximum, 60 premières secondes PCM, même résolution de fréquence/canaux que le décodeur. Pas de rééchantillonnage, normalisation ou downmix à l'import. Un WAV trop long est refusé. Les formats encodés sont signalés par leur codec réel, pas par l'extension ; le SHA-256 source est conservé.
- Le bouton « Spectrogramme et analyse locale » permet de choisir secondes de début, durée et canal de l'extrait déjà chargé ; calculer le graphique, toucher une cellule pour lire temps/fréquence/amplitude, puis exporter ou écouter l'extrait. Le graphique affiche les 300 premiers bins ; le Java CLI peut exporter tous les bins. Ce n'est pas encore une analyse streaming de fichiers longs.
- Le bouton Atelier Fourier conserve la décomposition, les modifications de bins et les reconstructions de la 0.8. Voir README-V0.8.md.
- En bas du laboratoire, comparaison A/B et vote à l'aveugle. Le résultat expérimental n'est pas une note de beauté. L'ordre est randomisé, mais il ne s'agit pas d'un double aveugle.

## 3. Indicateurs et formules
| Indicateur | Définition concrète | Usage |
|---|---|---|
| RMS | racine de la moyenne des carrés de l'amplitude | quantifier le niveau numérique moyen, pas les sones ni les dB SPL |
| dBFS | 20 log10(amplitude relative au maximum numérique) | comparer le niveau de deux signaux ; 0 dBFS = pleine échelle |
| Pic | amplitude maximale absolue | repérer un niveau élevé ; saturation à vérifier |
| FFT | calcul rapide de la transformée de Fourier discrète | décomposer le son en fréquences, amplitudes et phases |
| STFT | FFT successives d'un signal fenêtré (ici Hann) | visualiser les composantes au fil du temps |
| Résolution FFT | écart entre bins = fréquence d'échantillonnage / taille de FFT | séparer des pics proches, au prix d'une fenêtre plus longue |
| Harmonicité | degré d'alignement des pics secondaires sur une grille harmonique candidate | mesurer une propriété spectrale, pas la consonance ressentie |
| Rugosité (proxy) | potentiel d'interactions entre composantes proches | comparer sans déduire une préférence |
| Décroissance | taux d'atténuation exponentielle estimé si l'ajustement est satisfaisant | distinguer impacts et excitations durables |
| Entropie spectrale | dispersion de puissance entre fréquences, via Shannon | différencier spectres concentrés et diffus |
| Flux spectral | évolution du spectre d'une fenêtre à l'autre | repérer variations et attaques |
| Rapports / nombre d'or / Fibonacci | proximité numérique des rapports de fréquences avec des valeurs de référence | hypothèses à explorer, non lois universelles de beauté |
| Graphe / Markov | états et transitions, ici marche sur une gamme | fabriquer un motif original reproductible via une graine |
| Fractale | structure récursive finie, répétition à plusieurs niveaux | explorer une organisation autosimilaire sans prétendre au fractal infini |
| Note estimée | période candidate par autocorrélation normalisée | surtout des sons monophoniques, indéterminé si faible confiance |
| Accord / tonalité | histogramme de classes de hauteurs, scores de gabarits | suggestions heuristiques ; harmoniques et polyphonie peuvent tromper |
| Tempo | autocorrélation de l'enveloppe des attaques | estimer une cadence 60–180 BPM ; ambiguïté moitié/double possible |

Les définitions historiques plus détaillées restent dans docs/GUIDE-INDICATEURS.md et docs/models/.

## 4. Laboratoire physique et cymatique
Cliquer « Laboratoire physique et cymatique ».
### Oscillateur libre
L'équation x'' + 2γx' + ω₀²x = 0 décrit une masse reliée à un ressort avec frottement proportionnel à la vitesse. ω₀ = 2πf. La solution change selon γ : sous-amorti, critique, sur-amorti. Les paramètres du modèle sont f et γ ; le son convertit le déplacement calculé en échantillons, à une échelle arbitraire. Augmenter γ raccourcit la résonance sous-amortie. Ce n'est pas une mesure de pression.
### Excitation continue
x'' + 2γx' + ω₀²x = F sin(2πf_exc t). Le moteur intègre l'équation par Runge–Kutta d'ordre quatre, avec limite du pas de calcul. Dans cette interface la fréquence d'excitation est égale à la fréquence propre, afin d'illustrer la résonance. L'énergie injectée compense la dissipation en régime permanent.
### Modes
Superposition pondérée d'oscillateurs à rapports 1, 2,01, 3,8. Ce modèle est inspiré des vibrations modales sans identifier un instrument particulier. Les modes peuvent être inharmoniques. Les poids sont normalisés.
### FM et convolution
FM : x(t)=0,5 sin(2π f_c t + I sin(2π f_m t)). I contrôle la richesse des bandes latérales. La garde de bande utilise un seuil approximatif, car les bandes latérales sont théoriquement infinies. « FM avec écho » utilise un retard de 180 ms à gain 0,45, équivalent à une réponse impulsionnelle à deux impulsions, tronquée à la durée du son. Le moteur fournit aussi la convolution FIR linéaire générale bornée. Pas encore d'import de réponse impulsionnelle dans l'interface ni de réverbération de salle mesurée.
### Optimisation
Grille déterministe de 31 amortissements × 20 gains, compare deux cibles : RMS de 1 seconde et rapport RMS du dernier quart/RMS entier. Minimise (RMS obtenu − RMS cible)² + 0,25 × (rapport obtenu − rapport cible)². La valeur initiale est incluse dans la grille ; le coût ne peut empirer. Cet optimum est limité à la grille et aux critères retenus. Le réglage n'est pas une prédiction d'agrément.
### Graphe, Markov et fractales
Une marche à graine fixe sur les degrés d'une gamme relie un état à lui-même et ses voisins (avec limites aux extrémités). Le motif fractal génère un nombre fini de notes (2^profondeur), en variant la hauteur selon le nombre de bits à 1 de l'indice de la note. Les deux produisent des sons originaux, non entraînés sur des œuvres. Les paramètres de l'interface sont volontairement simples ; la CLI donne accès à la graine et à la profondeur.
### Cymatique et Chladni
Pour une plaque mince, isotrope et rectangulaire simplement appuyée, D=E h³/[12(1−ν²)], et f_mn=(π/2)√(D/(ρ h))[(m/Lx)²+(n/Ly)²].
- E = module de Young (Pa), h = épaisseur (m), ρ = masse volumique (kg/m³), ν = coefficient de Poisson, Lx/Ly = dimensions (m).
- Le modèle par défaut représente une plaque carrée théorique d'aluminium, 30 cm par 30 cm, 1 mm d'épaisseur. Le moteur recherche le mode le plus proche dans la grille m,n=1…20.
- La forme propre est sin(mπx/Lx) sin(nπy/Ly). Sur une plaque carrée, on peut mélanger les modes (m,n) et (n,m) de même fréquence. La ligne nodale est le lieu de déplacement nul ; le visuel la rend claire, les lobes sont colorés selon le signe.
- Choisir une fréquence (par exemple 535, 829, 1097 Hz), calculer 2D et 3D. L'écran montre la fréquence propre réellement sélectionnée et l'écart à la demande. La figure peut différer des photographies : leurs plaques, fixations, source et matériau ne sont pas connus.
- Le maillage 3D est une projection animée volontairement ralentie. Générer le son du mode, puis l'écouter : l'horloge de l'animation suit la position du lecteur pour ce son. Ce n'est pas une image de chaque cycle acoustique réel ni une simulation des grains de sable. Aucun réglage automatique ne garantit la reproduction exacte d'une figure photographiée.

## 5. Java autonome (PC)
Installer un véritable JDK 17. Maven facultatif : `mvn clean verify`. Alternative hors ligne : `scripts\validate.cmd` ou `sh scripts/validate.sh`. Le moteur et les tests scientifiques sont communs. Pas d'interface graphique Java desktop : CLI et exports CSV/WAV/JSON.

Installer FFmpeg et ffprobe pour les formats encodés. Les commandes suivantes s'exécutent depuis la racine après la compilation hors ligne. Les chemins de sortie doivent être nouveaux.

```
java -cp target/offline-classes com.ivorama.sound.lab.DesktopAudioCli data/reference/ORAMA-Test-250Hz.mp3 rapport.json decode.wav
java -cp target/offline-classes com.ivorama.sound.lab.ResearchCli analyse data/reference/ORAMA-Test-250Hz.wav 0 0 2
java -cp target/offline-classes com.ivorama.sound.lab.ResearchCli excerpt decode.wav 0 0.25 1 extrait.wav
java -cp target/offline-classes com.ivorama.sound.lab.ResearchCli stft decode.wav 0 0 2 spectrogramme.csv
java -cp target/offline-classes com.ivorama.sound.lab.ResearchCli compare decode.wav extrait.wav
java -cp target/offline-classes com.ivorama.sound.lab.ResearchCli oscillator oscillateur.wav 440 3
java -cp target/offline-classes com.ivorama.sound.lab.ResearchCli forced force.wav 440 3
java -cp target/offline-classes com.ivorama.sound.lab.ResearchCli modal modes.wav 220 3
java -cp target/offline-classes com.ivorama.sound.lab.ResearchCli fm fm.wav 440 2
java -cp target/offline-classes com.ivorama.sound.lab.ResearchCli echo echo.wav 440 2
java -cp target/offline-classes com.ivorama.sound.lab.ResearchCli fit 440 0.1 0.2
java -cp target/offline-classes com.ivorama.sound.lab.ResearchCli walk marche.wav 220 42
java -cp target/offline-classes com.ivorama.sound.lab.ResearchCli fractal fractale.wav 220 5
java -cp target/offline-classes com.ivorama.sound.lab.ResearchCli plate 535 -0.5 plaque.csv
```
`analyse/excerpt/stft` arguments : chemin, canal indexé à 0, départ secondes, durée secondes. `plate` : fréquence, mélange [-1,1], CSV x/y/z normalisé. `fit` : fréquence, RMS cible, rapport RMS dernier quart/entier. `walk` dernier argument graine, `fractal` profondeur, `fm/echo` indice FM ; `oscillator/forced/modal` amortissement. La CLI fixe généralement la génération à 24 kHz. Les WAV peuvent être écoutés avec le lecteur du PC puis réimportés.

## 6. Limites et suite de la recherche
Le téléphone doit faire l'objet du cahier de recette fourni. Points non terminés : streaming long au-delà de 60 s, sélection préalable au décodage, réverbération par réponse mesurée intégrée à l'UI, calibration de la plaque/conditions aux limites réelles, modèles complexes de polyphonie, validation perceptive humaine. Pour le Java, ni Maven ni JDK 17 réel n'ont été exécutés dans cet environnement (compilation avec JDK 21, cible 17, sans ct.sym) ; pour Android pas d'assembleDebug ni test matériel. L'application n'est donc pas déclarée prête sans réserve. 
