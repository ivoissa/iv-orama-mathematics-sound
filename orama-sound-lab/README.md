# Module lab — application d'écoute

Java pur. `LabImporter` copie et analyse un flux WAV autorisé (pas de réécriture de source). `BlindTrial` randomise l'ordre de présentation, exige deux lectures terminées, sépare cinq notes ordinales (1–7 ou vide), conserve le CSV avant de révéler les identités. `LabControls` change uniquement la pondération du composite. Pas de MediaPlayer ni dépendance Android dans ce module ; l'adaptateur Android signale les fins de lecture. Les tests simulent ces événements, ils ne prouvent pas la lecture audio.

Voir [guide pédagogique](../docs/GUIDE-INDICATEURS.md), [Android](../android-app/README.md) et [protocole](../docs/PROTOCOLE-ECOUTE.md).
