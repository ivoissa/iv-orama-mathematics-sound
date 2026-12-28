# IV-ORAMA Sound 0.8.0 — validation Android

## Résultats effectivement exécutés
- 178 tests historiques d'analyse + 21 tests historiques du laboratoire + 19 nouveaux : **218/218**, zéro échec. Les deux éditions ont été compilées et leurs tests exécutés séparément par scripts/validate.sh.
- 68 fichiers Java des modules (sources et tests) identiques SHA-256 dans les deux distributions (MOTEUR-SHA256-V8.txt).
- Deux rapports d'analyse WAV de référence identiques structurellement aux résultats 0.7.0, hors engineVersion (0.8.0) ; aucune régression analytique constatée sur ces deux cas.
- Reconstruction complète du canal 1 du bol frappé : **1 440 000 échantillons PCM16 identiques** à l'original. Test indépendant NumPy/Python.
- Synthèse harmonique de 1 s (250 Hz, 4 oscillateurs) : comparaison indépendante à la formule, erreur maximale 1,5255428865053322e-05 sur amplitude normalisée, compatible avec la quantification PCM16. Réimport et rapport JSON schéma 6 réussis.
- Cas unitaires : FFT inverse et phases, isolation, DC/Nyquist, zéro-padding, recouvrement, enveloppe, déterminisme, anti-écrêtage, limites, WAV et non-écrasement.
- Analyse syntaxique des 3 classes Android réussie (sans liaison avec Android SDK). Les nouvelles fonctionnalités interactives n'ont pas été exécutées sur un téléphone dans ce contrôle.

## Reproduction
`sh scripts/validate.sh` (Windows : `scripts\validate.cmd`). `python scripts/verify_v8_sound.py` (NumPy nécessaire).
Logs : tests-v8.log, verify-v8.log et full-fourier-v8.log (preuves du banc Java ; même source dans Android). Android : android-syntax-v8.log.

## Limites de certification
JVM 21, cible bytecode Java 17 ; ct.sym indisponible donc vérification exacte des API Java 17 non certifiée. Maven, Gradle et SDK Android non disponibles : pas de build Maven/Gradle, pas de lint, pas d'APK, pas d'essai Android 0.8.0. Les scripts Windows ne sont pas exécutés ici. La version Java propose CLI et API mais pas GUI. Le canal entier reconstruit est mono (canal choisi), non le stéréo complet ; FFT locale sur 16 384 échantillons. Le modèle d'agrément n'est pas validé scientifiquement. Aucun son de référence n'a été remplacé.
