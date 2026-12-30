# Références artificielles de test
Deux effets sonores générés par IA pour le projet Techniques : bol frappé (30 s) et bol continu (40 s). WAV PCM16 stéréo 48 kHz ; fichiers inchangés. Ils ne constituent pas une mesure acoustique sur un instrument physique. Voir SHA256SUMS.txt, et les JSON dans reports/.

## Paire de contrôle ajoutée en 0.9.0
- ORAMA-Test-250Hz.wav : sinusoïde originale de 250 Hz, 2 secondes, mono 44,1 kHz PCM16, attaque 20 ms, relâchement 80 ms.
- ORAMA-Test-250Hz.mp3 : encodage de ce WAV en MP3 à 128 kbit/s (libmp3lame). Aucun morceau préexistant ni musique commerciale.
- Le MP3 et le WAV partent de la même source ; ils permettent de comparer les indicateurs avant/après compression. Ne pas s'attendre à des signaux bit-identiques.
