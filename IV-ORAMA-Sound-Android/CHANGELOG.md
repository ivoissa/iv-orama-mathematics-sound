# 0.9.0 — Import MP3
- Décodage local sur Android (MediaExtractor/MediaCodec) et adaptateur optionnel FFmpeg sur Java desktop.
- Analyse et écoute sur copie WAV PCM16, mono/stéréo, sans rééchantillonnage, normalisation ou conversion de canaux imposés.
- Limite MP3 explicite : 64 Mio par fichier, 60 premières secondes décodées ; indication si le signal dépasse cette limite.
- Vérification du contenu, annulation pendant le décodage, nettoyage des fichiers intermédiaires, empreinte SHA-256 de la source MP3 et du WAV analysé, provenance JSON et CSV.
- Paire de test WAV/MP3 de 250 Hz. Fonctions 0.8.0 conservées.
- JSON mathématique version de schéma 6 inchangée ; engineVersion 0.9.0, ajout optionnel inputAudio au rapport d'import MP3. CSV : quatre colonnes de provenance ajoutées en fin de ligne.

# 0.8.0 — Synthèse et atelier Fourier

- FFT inverse locale et sur canal entier par recouvrement sinusoïdal.
- Édition de gain/phase par bin, isolation.
- Synthèse additive de rapports mathématiques, phases et enveloppe exponentielle, attaque/relâchement, trémolo.
- Export WAV PCM16 protégé contre écrasement ; interface Android colorée, dB et forme d’onde.
- Noyau historique conservé ; engineVersion 0.8.0, schéma JSON 6 inchangé.

# Révision de distribution 0.7.0-r1

- Deux archives autonomes, moteur Java identique.
- Export JSON compatible via Files.write UTF-8, création exclusive conservée.
- Aucun changement des formules mathématiques, données ou schémas de rapport.

# CHANGELOG

## 0.7.0 — 24 décembre 2026
- Module lab : import WAV, contrôle de lecture A/B, notes séparées, persistance CSV, pondération.
- Candidat source Android natif et guide explicatif ; Gradle/SDK absents, APK non construit.
- 178 tests moteur + 21 tests lab ; résultats analytiques V0.6 inchangés hors métadonnées.


## 0.6.0 — 24 décembre 2026
- Module evaluation pur Java : composite H / inverse rugosité, poids configurables, couverture, contributions, ablation, sensibilité et comparaison.
- Profil YAML par défaut et alternatif ; JSON schéma 6, OSCI reste null.
- 178 tests hors ligne (154 hérités, 24 nouveaux), contrôle Python indépendant.
- Protocole d’écoute et modèle CSV vierge pour future application Android ; aucune calibration perceptive.


## 0.5.0 — 24 décembre 2026
- Dimension de Higuchi, entropie ordinale, récurrence et références logistiques purement numériques.
- STFT : fréquence dominante, centroïde, dispersion, entropie et flux temporels.
- Paramètres dynamics.yml, JSON schéma 5 et résultats V0.4 intégralement préservés.
- 154 tests hors ligne (123 repris, assertions de schéma actualisées ; 31 nouveaux). Tests des WAV avec réutilisation contrôlée, déterminisme réexécuté.
- Contrôle Python/NumPy indépendant de toutes les fenêtres actives et des témoins.
- Ni fractalité/chaos physique démontré, ni score OSCI ; Maven/JUnit, API Java 17 et Android à certifier.

## 0.4.0 — 24 décembre 2026
- Phase psychoacoustique intégrée : grille harmonique, proxy de rugosité inspiré Sethares, battements candidats, équilibre spectral.
- Nouveau module entropy : Shannon, graphe dirigé, transitions Markov estimées, témoins d’ordre reproductibles.
- Configuration perception-info.yml, JSON schéma 4, résultats V0.3 préservés.
- 123 tests hors ligne (88 repris dont 2 assertions de schéma actualisées, 35 nouveaux), contrôle Python indépendant.
- Pas d’OSCI ni de calibration perceptive ; Maven/JUnit et API Java 17 à certifier.

## 0.3.0 — 24 décembre 2026
- Nouveau module pattern et modèles Fibonacci exact, φ, premiers, zêta réelle et symétrie miroir.
- Témoins appariés logarithmiques et permutations RMS reproductibles, références fixées avant comparaison.
- Configuration pattern.yml et JSON schéma 3 ; conservation des résultats V0.2.0.
- 88 tests hors ligne (56 repris, 32 nouveaux ; assertion de version JSON actualisée).
- Contrôle indépendant Python des témoins et résultats ; aucun avantage de proximité observé pour les trois familles sur ces deux WAV.
- Maven/JUnit et API Java 17 toujours à certifier.

## 0.2.0 — 24 décembre 2026
- Analyse RMS temporelle et ajustement exponentiel local avec critères explicites de rejet.
- Interpolation des pics et comparaison à trois résolutions FFT par défaut.
- Relations de rapports entre pics, sans inférence de fondamentale ou score OSCI.
- Configuration avancée séparée, JSON schéma 2, mesures historiques reproduites exactement.
- 56 tests hors ligne (36 historiques + 20 nouveaux), validation NumPy indépendante à trois résolutions.
- Maven/JUnit et API Java 17 toujours non certifiés dans cet environnement.

## 0.1.0 — 24 décembre 2026
- Création de six modules Maven indépendants et du modèle de configuration.
- Propriétés oscillatoires, rapports fréquentiels, harmoniques descriptives, enveloppe exponentielle.
- FFT radix-2, spectre moyenné et mesures PCM16 WAV en lecture seule.
- Proxy exploratoire de proximité de rapports rationnels, pas de calibration psychoacoustique.
- 36 cas de validation hors ligne, adaptateur JUnit 5 et contrôle indépendant NumPy des deux références.
- README par modèle, plan de recherche, JSON et rapport de validation.
- Limites : Maven non exécuté, APIs Java 17 et Android non validées, absence d'OSCI, aucune mesure physique.

## 0.15.0-candidate
- Noyau ResearchSound : STFT, oscillateurs, RK4, modes, FM, convolution/écho, optimisation, estimations musicales, marche et motif récursif, plaque théorique.
- Import par codec réel MP3/FLAC/AAC/Vorbis/Opus ; Android vues laboratoire physique et spectrogramme.
- Voir README et rapport de validation pour les limites.

## 0.15.1-candidate
- Dictionnaire 173 entrées et recherche Android.
- Spectre local, courbes par bin, somme partielle et fusion complète.
- Relief 3D statique, animation facultative, mélange diagonal neutralisé pour la visualisation.
- Résultat d’optimisation remplacé au lieu d’être empilé.
- Vue 3D temps–fréquence–niveau, avec parcours et suivi de lecture.
