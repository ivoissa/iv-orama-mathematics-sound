# IV-ORAMA Sound 0.9.0 — Java autonome
Le moteur Java et toutes les fonctions 0.8.0 (analyse, synthèse, Fourier) restent disponibles. La nouvelle entrée audio accepte WAV PCM16 et MP3, en préservant les originaux.

## Compilation
JDK complet 17+ ; Maven : `mvn clean verify`. Alternative hors ligne : `scripts\validate.cmd` (Windows) ou `sh scripts/validate.sh` (Linux/macOS).

## Analyser un MP3
Installer FFmpeg **et ffprobe** sur le PC, disponibles dans PATH (ou variables ORAMA_FFMPEG et ORAMA_FFPROBE pointant vers les exécutables). Cette dépendance externe n'est pas nécessaire pour WAV, ni pour l'édition Android.
Après compilation hors ligne, depuis la racine :
```
java -cp target/offline-classes com.ivorama.sound.lab.DesktopAudioCli data/reference/ORAMA-Test-250Hz.mp3 rapport.json decode.wav
```
Le dernier argument est facultatif. Le WAV décodé permet l'usage des commandes Fourier historiques. La sortie JSON identifie le SHA-256 du MP3 d'origine et du WAV analysé ; le WAV classique conserve le schéma historique. Les sorties doivent être nouvelles. Aucune GUI desktop n'est fournie.
Pour WAV seul, FFmpeg n'est pas nécessaire :
```
java -cp target/offline-classes com.ivorama.sound.lab.DesktopAudioCli data/reference/ORAMA-Test-250Hz.wav rapport-wav.json
```
MP3 : mono/stéréo, 8–48 kHz, max 64 Mio source, au plus 60 s décodées ; le booléen truncatedToFirst60DecodedSeconds signale une coupe. WAV : PCM16 mono/stéréo, 8–48 kHz, 16 Mio et 60 s. FLAC/AAC/OGG non pris en charge dans cette livraison. Pas de resampling ni normalisation forcés. Les décodeurs peuvent différer sur les délais/paddings de codec ; les mesures concernent le PCM obtenu, pas une reconstruction du WAV original.
[Guide 0.8 des fonctions Fourier et synthèse](README-V0.8.md) · [Validation 0.9](reports/VALIDATION-V9.md).
