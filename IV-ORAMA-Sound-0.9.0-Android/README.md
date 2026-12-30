# IV-ORAMA Sound Lab 0.9.0 — Android
Application d'analyse et de synthèse mathématique. Import WAV PCM16 et MP3 décodé localement, sans Internet ni FFmpeg à installer sur Android.

## Installation Android Studio
Décompresser l'archive dans un dossier neuf, ouvrir sa racine contenant settings.gradle. SDK 35, minSdk 34 (Android 14), target 35, Java 17, AGP 8.7.3, Gradle 8.9 comme la 0.8.0. Si nécessaire, depuis une installation Gradle 8.9 : gradle wrapper --gradle-version 8.9. Le wrapper JAR n'est pas livré ; réutiliser les fichiers wrapper de ton précédent projet s'ils correspondent à Gradle 8.9. Ne pas écraser le nouveau app/build.gradle ni les nouvelles sources. Synchroniser puis Run ou `.\gradlew.bat :app:assembleDebug` sous Windows.
Le même moteur est embarqué localement ; aucune autre archive nécessaire.

## Recette sur Fold 5
1. Son 1 : « Charger le WAV de test (250 Hz) ». Son 2 : « Charger le MP3 de test (250 Hz) ». Écouter, comparer fréquence dominante et indicateurs (le WAV est la source de l'encodage MP3). Vérifier que le MP3 est marqué comme décodé.
2. Sur un slot, « Importer un WAV ou MP3 », choisir un MP3 de la bibliothèque du téléphone, attendre « Analyse terminée ». Vérifier l'écoute, Fourier (bin, amplitude, phase, reconstruction) et export JSON.
3. MP3 de plus de 60 s : l'app conserve et analyse les 60 premières secondes décodées. L'indication « Extrait » doit apparaître. Tester aussi un fichier invalide et l'annulation.
4. Le rapport MP3 contient inputAudio.originalSha256, decoder et truncatedToFirst60DecodedSeconds ; sha256 désigne le fichier WAV réellement analysé. Le CSV A/B conserve ces informations dans quatre colonnes finales. Comparer les clips ayant même durée et paramètres.
5. Les deux bols précédents, les modèles mathématiques, la synthèse, les exports WAV et l'interface colorée sont conservés.

MP3 : mono/stéréo, 8–48 kHz, maximum 64 Mio source, jusqu'à 60 s de signal décodé. WAV PCM16 : 16 Mio et 60 s. Pas de changement volontaire de fréquence d'échantillonnage, de canaux ni de gain. Certains décodeurs peuvent inclure des échantillons de délai/padding différents ; les résultats concernent le PCM réellement décodé. Autres formats non annoncés.

[Guide 0.8](README-V0.8.md) · [Validation 0.9](reports/VALIDATION-V9.md). SDK/Gradle non disponibles ici ; pas d'APK 0.9 ni d'exécution sur téléphone revendiqués.
