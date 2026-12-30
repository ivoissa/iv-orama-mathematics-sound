# Rapport de validation — IV-ORAMA Sound 0.15.0 candidat
Base : deux archives 0.9.0. Cible : Java 17 et Android API 35 (min34).
## Résultats effectivement exécutés
| Contrôle | Java | Android (moteur hors SDK) |
|---|---:|---:|
| Compilation hors ligne, 10 modules séparés, lint et Werror | succès | succès |
| ValidationSuite historique | 178/178 | 178/178 |
| LabValidation historique | 47/47 | 47/47 |
| ResearchValidation : 46 contrôles analytiques | 46/46 | 46/46 |
| Total des suites du moteur par distribution | 271/271 | 271/271 |
| Régression fichiers WAV et Fourier 0.8 | 5 résultats PASS | moteur commun, contrôle d'identité des sources |
| Intégration FFmpeg réelle | 6 contrôles script historique MP3 ajusté + 4 codecs supplémentaires | non applicable |
| Analyse syntaxique Android | non applicable | 5 fichiers Java, succès |
| Contrat du décodeur Android avec faux codec | non applicable | 7 groupes de contrôles, succès |
| Exécution CLI analyse/oscillateur/STFT | succès | non applicable |
| Maven, compilation Gradle Android avec SDK, APK, tests Fold5 | non exécutés | non exécutés |

Les deux distributions embarquent les mêmes sources de moteur et de tests hors adaptateurs et CLI spécifiques. Compilation exécutée avec JDK 21 en cible Java 17 ; ct.sym absent, donc pas de garantie complète de la disponibilité des API Java 17. Gradle/SDK Android indisponibles. Le test du faux codec valide le comportement de l'adaptateur (formats, EOS, offsets, PCM, ressource, refus) et non les codecs réels Android. La syntaxe seule ne valide pas les liaisons de symboles Android. La construction de l'APK et les tests matériels constituent des portes de sortie ouvertes, pas des succès.

## Matrice par phase
| Phase | Implémentation et preuve | Point restant |
|---|---|---|
| 0.10 | STFT amplitude/frequence de sinus exact, silence, limites de fenêtres ; extrait et blocs RMS/pic ; comparaison A/B ; formats vérifiés sur FFmpeg | streaming gros fichiers et sélection avant décodage non réalisés ; visualisation Android à recetter |
| 0.11 | solution analytique libre, 3 régimes, conditions initiales, modes ; RK4 forcé avec comparaison régime permanent ; tests état initial et enveloppe | interface excitation à fréquence propre, pas de mesure d'instrument |
| 0.12 | FM, écho, convolution FIR, contrôle de bande ; cas convolution connue et index zéro | pas de réverbération mesurée à importer dans UI |
| 0.13 | recherche discrète du gain et de γ, coût multicritère et déterminisme | pas d'optimum global continu ni de préférence humaine |
| 0.14 | note monophonique, accord Do majeur synthétique, tempo 120, refus silence, génération par marche déterministe | tonalité et accord heuristiques, pas de corpus musical représentatif ni polyphonie robuste |
| 0.15 | récurrence finie, modèle analytique de plaque, conditions aux limites, modes dégénérés, symétrie, lois d'échelle ; visuels 2D et maillage 3D programmés ; horloge lecteur | tests Android, calibration physique, simulation sable, étude perceptuelle |

Les phases identifient les contrôles par préfixe 10–15. Elles ont été intégrées et testées par suites dans cette livraison, sans publication de six versions intermédiaires indépendantes. Les résultats d'optimisation, d'estimation musicale et de cymatique sont des hypothèses mesurables, pas des preuves d'harmonie esthétique. La version est un candidat.

## Régression et tests d'intégration
- Les rapports des deux bols sont inchangés hors engineVersion.
- Reconstruction Fourier intégrale : **1 440 000 échantillons PCM16 identiques**.
- Synthèse historique : erreur maximale de quantification 0,0000152554 ; réimport JSON schéma 6.
- MP3 : PCM identique à la conversion directe FFmpeg, source non changée, WAV inchangé, vrai fichier 63 s limité à 60, fichier invalide refusé, sortie existante protégée, FLAC sous suffixe .mp3 reconnu selon le contenu. Le dernier contrôle remplace l'ancien refus volontaire du FLAC.
- FLAC, AAC, Vorbis, Opus : chacun testé avec encodage réel d'un sinus original à 250 Hz, décodage puis comparaison exacte des échantillons contre FFmpeg direct, hash du fichier source préservé.
- Exemple CLI : analyse 1 s du WAV intégré à 250 Hz = note estimée Si3, 250,57 Hz, corrélation 0,9979 ; spectrogramme 84×1025 ; RMS 0,08778. Note/accord/tempo indéterminés selon les conditions sont des résultats acceptables.
- Pas de benchmark de performance sur Fold5 ; la taille STFT est bornée à 240 fenêtres, la convolution générale à 20 millions de multiplications, la recherche de mode à 20×20, les signaux d'entrée à des durées et tailles documentées. Ces bornes ne constituent pas une mesure de latence.

## Recette
Voir docs/CAHIER-DE-RECETTE-V15.md. L'utilisateur doit valider installation, comportement natif, ergonomie, graphiques et écoute. Les logs textuels bruts des exécutions disponibles sont placés dans reports/v15. 
