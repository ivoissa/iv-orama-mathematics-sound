# IV-ORAMA Sound 0.8.0 — moteur et laboratoire de synthèse

## Nouveautés
1. Atelier Fourier inversible : décomposer une fenêtre sur un canal, inspecter amplitude/phase/fréquence, éditer les bins, isoler une composante, reconstruire une fenêtre ou un canal entier.
2. Synthèse additive déterministe : base Hz, phases, rapports, amplitudes, famille mathématique, décroissance exponentielle, attaque, relâchement, trémolo.
3. Création/export WAV PCM16, analyse par le moteur historique et écoute A/B.
4. Dans Android : boutons colorés, définitions mises en valeur, affichage spectral dB ou linéaire et forme d'onde réelle, export des paramètres de l'expérience.

## Exécuter le moteur Java (sans SDK Android)
Prérequis JDK complet 17+ (JDK 21 recommandé) et Maven 3.9+ : mvn clean verify.
Alternative hors ligne sous Windows : scripts\validate.cmd ; Linux/macOS : sh scripts/validate.sh.
Ensuite, depuis la racine :
```sh
java -cp target/offline-classes com.ivorama.sound.lab.SoundLabCli synth son.wav HARMONIC 220 4 5 1 0 0.7 0 0
java -cp target/offline-classes com.ivorama.sound.lab.SoundLabCli fft son.wav extrait.wav 0 0.30
java -cp target/offline-classes com.ivorama.sound.lab.SoundLabCli isolate son.wav composante.wav 0 0.30 75
java -cp target/offline-classes com.ivorama.sound.lab.SoundLabCli fft son.wav modifie.wav 0 0.30 75 0.5 90
java -cp target/offline-classes com.ivorama.sound.lab.SoundLabCli full son.wav canal.wav 0 0.30 75 0.5 90
```
Syntaxe synth : sortie, famille, base Hz, durée s, nombre de composantes, pente d'amplitude, écart de phase degrés, lambda s⁻¹, trémolo Hz, profondeur 0–1. Les familles sont HARMONIC, PYTHAGOREAN, GOLDEN, FIBONACCI, PRIME ; paramètres libres via l'API MathematicalSynth.Parameters. Pour fft/full : entrée, sortie, canal (0 gauche, 1 droite), position relative 0–1, puis triplets optionnels bin/gain/phase relative degrés. La position ne concerne que l'inspection locale pour full ; la reconstruction full porte sur le canal entier. isolate accepte un seul bin après la position. Le bin 75 est un simple exemple à modifier selon les pics affichés. Les chemins de sortie ne doivent pas préexister.
Pour analyser un son : scripts\analyze.cmd son.wav rapport.json (Windows) ou sh scripts/analyze.sh son.wav rapport.json.

Documentation des formules : [Fourier et synthèse](docs/models/fourier-synthese/README.md).
[Guide des indicateurs](docs/GUIDE-INDICATEURS.md) · [Protocole d'écoute](docs/PROTOCOLE-ECOUTE.md) · [Historique 0.7](README-V0.7.md).
