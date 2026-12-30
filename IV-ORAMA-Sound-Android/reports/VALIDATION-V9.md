# Validation IV-ORAMA Sound 0.9.0 — Android

- 178 tests historiques d'analyse + 47 tests laboratoire (40 antérieurs, 7 nouveaux) = **225/225**, zéro échec. Compilation et tests Java hors ligne exécutés séparément dans les deux éditions.
- 6 tests indépendants sur le vrai décodeur FFmpeg : MP3 décodé identique au PCM obtenu directement via FFmpeg, SHA-256 du MP3 inchangé, WAV direct inchangé, MP3 réel de 63 s limité explicitement à 60 s, fichier invalide refusé, sortie préexistante protégée, FLAC déguisé en MP3 refusé.
- 5 contrôles 0.8 de non-régression : deux rapports de référence identiques hors engineVersion, reconstruction exacte de 1 440 000 échantillons PCM16, synthèse numérique conforme et réimport WAV.
- Android : syntaxe des 4 classes UI/adaptateur contrôlée. Le nouvel adaptateur AndroidMp3Decoder a été compilé et exécuté contre des doubles de test Java du contrat MediaCodec/MediaExtractor : 3 scénarios réussis (format/EOS/offset/stéréo/nettoyage, formats refusés, annulation). Les doubles sont uniquement dans scripts/codec-contract et ne sont pas inclus dans app.
- Les deux WAV historiques sont strictement inchangés. Nouvelle paire de référence 250 Hz WAV/MP3 fournie.

## Limites de validation réelles
Le SDK Android, Gradle et Maven ne sont pas installés dans cet environnement. **Aucune compilation APK, aucune liaison réelle avec android.jar et aucune exécution sur Fold 5 ne sont revendiquées.** Le test de contrat simulé ne remplace pas un test sur Android. JDK 21, cible bytecode Java 17 ; ct.sym indisponible, donc les API Java 17 exactes ne sont pas certifiées ici. Le décodeur Java desktop nécessite FFmpeg/ffprobe installés ; l'Android utilise le décodeur natif et ne requiert pas ces outils. Autres formats non pris en charge.
Les logs FFmpeg dans l'édition Android proviennent du banc desktop, pas d'un appareil Android.

## Reproduire
- Chaque édition : sh scripts/validate.sh (ou scripts\validate.cmd sur Windows).
- Java : python scripts/verify_v9_mp3.py, python scripts/verify_v8_sound.py.
- Android : java scripts/ParseAndroid.java, java scripts/CheckCodecContract.java, puis sur poste équipé : gradlew :app:assembleDebug et recette README.md sur téléphone.
