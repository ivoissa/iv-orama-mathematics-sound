# Cahier de recette — IV-ORAMA Sound 0.15.0 candidat
Date : 30 décembre 2026. Plateforme cible : Galaxy Z Fold 5 / Android Studio Windows.
Pour chaque ligne indiquer : OK / KO / non testé ; version Android, capture ou log, résultat réel. En cas d'échec ouvrir un ticket avec le numéro, paramètres et fichier si partage autorisé. Tester d'abord installation, imports, audio, puis expériences.

| ID | Action à réaliser | Résultat attendu | Statut utilisateur |
|---|---|---|---|
| A01 | Ouvrir le dossier Android neuf, Gradle Sync, Make Project | SDK35/JDK17, compilation sans erreur | à tester |
| A02 | Build APK debug puis installer sur Fold5 | APK dans app/build/outputs/apk/debug ; lancement sans crash | à tester |
| A03 | Charger WAV 250 Hz dans Son 1 | fréquence dominante proche de 250 Hz, durée ~2 s, lecture audible | à tester |
| A04 | Charger MP3 250 Hz dans Son 2 | fréquence proche 250 Hz ; provenance MP3, PCM décodé ; écarts possibles | à tester |
| A05 | Charger et écouter les deux bols embarqués | frappé et continu différenciables, analyses affichées | à tester |
| A06 | Importer FLAC, M4A AAC, Ogg Vorbis, Opus mono/stéréo 8–48 kHz | codec identifié dans JSON, lecture ; erreur explicite si codec natif indisponible | à tester |
| A07 | Un faux fichier audio, vide, WAV non PCM16, taux 96 kHz, multicanal | refus clair, aucun remplacement des clips chargés | à tester |
| A08 | MP3 de 63 s ; WAV de 63 s | MP3 préfixe 60 s et drapeau true ; WAV refusé | à tester |
| A09 | Fourier ancien : sélectionner une fenêtre ; isoler et reconstruire | fréquence/amplitude/phase affichées, export audible, absence de crash | à tester |
| A10 | Comparer WAV / MP3 ; exporter JSON | champs de provenance, RMS et pic, écarts A/B, aucune préférence imposée | à tester |
| B01 | Spectrogramme WAV 250 Hz : début 0, durée 2, canal 0 | raie horizontale près de 250 Hz ; toucher pour lire temps/fréquence/niveau | à tester |
| B02 | Extrait début 1 s, durée 1 s ; exporter | WAV mono ~1 s ; réimport possible | à tester |
| B03 | Analyse bol : blocs de 0,5 s | RMS/pic évoluent au fil du temps ; vérifier note/tempo indéterminés possibles | à tester |
| B04 | Analyse stéréo : sélectionner les deux canaux | résultats propres au canal, pas de rééchantillonnage implicite | à tester |
| C01 | Oscillateur libre 440 Hz, γ=1 puis 10 | fréquence près de 440 Hz ; extinction beaucoup plus rapide pour 10 | à tester |
| C02 | Excitation continue 440 Hz, γ=3 | montée puis régime oscillatoire, audible avec gain PCM de protection | à tester |
| C03 | Synthèse modale 220 Hz, γ=3 | plusieurs composantes proches de 220, 442 et 836 Hz | à tester |
| C04 | FM indice 0 puis 2 ; même fréquence 440 Hz | index 0 quasi sinusoïde, index 2 enrichit le spectre | à tester |
| C05 | FM avec écho | retard audible selon le signal ; durée fixée 4 s | à tester |
| C06 | Optimisation cible RMS 0,10, rapport 20 % | génère le signal optimisé ; réimport et mesure ; objectif expérimental | à tester |
| D01 | Analyse WAV sinusoïde La4 (440 Hz) | note La4 ou valeur proche ; confiance de corrélation élevée | à tester |
| D02 | Utiliser un accord Do majeur de test original et un rythme 120 BPM | accord/tempo proches lorsque suffisamment nets ; tonalité incertaine permise | à tester |
| D03 | Marche Markov puis motif fractal, deux exécutions identiques | résultats reproductibles avec mêmes réglages | à tester |
| E01 | Cymatique demander 535 Hz, mélange 0 | mode (m,n), fréquence propre voisine et écart affichés, figure 2D colorée + 3D | à tester |
| E02 | 829, 1097, 1453, 2355, 5020 Hz | modes sélectionnés selon le modèle ; certaines fréquences peuvent sélectionner le même mode | à tester |
| E03 | Mélange -1, 0, 1 à un mode non diagonal | lignes nodales changent ; les bords restent des nœuds | à tester |
| E04 | Générer le son du mode et écouter ; pause/reprendre | horloge 3D suit la position du lecteur, animation ralentie non stroboscopique | à tester |
| F01 | Exporter son et recette, charger le résultat en Son 1 ou 2 | fichier conservé, analyse accessible, lecture | à tester |
| F02 | Essai A/B à l'aveugle puis export CSV | vote possible après les deux écoutes ; mesures et noms masqués pendant le vote | à tester |
| F03 | Répéter 10 imports/copier/exporter ; tourner écran, plier/déplier et arrière-plan | pas de crash/ANR ; lecture s'arrête hors écran ; vérifier conservation de session (non garantie lors de recréation de l'activité) | à tester |
| F04 | Comparer performance sur WAV 60 s et petits fichiers | noter temps réel, réactivité, mémoire ; aucun seuil Fold5 validé à ce stade | à tester |

## Tests Java PC
- J01 : JDK 17 complet, `mvn clean verify` puis `scripts\validate.cmd`. Attendre 178 + 47 + 46 contrôles réussis ; Maven exécute la nouvelle suite via JUnit.
- J02 : exécuter les commandes README (analyse, extrait, STFT CSV, comparaison et chaque synthèse). Relire WAV et paramètres.
- J03 : FFmpeg et ffprobe dans le PATH, Python : `python scripts/verify_v9_mp3.py` puis `python scripts/verify_v15_formats.py`.
- J04 : `python scripts/verify_v8_sound.py` : analyses historiques inchangées hors version, reconstruction PCM16 intégrale et quantification synthèse.
- Aucune conclusion de préférence générale ne peut être tirée de quelques écoutes. Pour une étude : plusieurs auditeurs, répétitions randomisées, mêmes niveaux et équipements, données exportées anonymes, protocole défini avant analyse.
