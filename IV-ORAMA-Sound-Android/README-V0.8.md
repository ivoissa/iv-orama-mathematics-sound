# IV-ORAMA Sound Lab 0.8.0 — Android
Laboratoire coloré d'analyse et de synthèse originale mathématique, sans réseau ni IA.

## Installation Android Studio
Décompresser l'archive dans un dossier neuf, ouvrir sa racine contenant settings.gradle. SDK 35, minSdk 34 (Android 14), target 35, Java 17, AGP 8.7.3, Gradle 8.9 comme la 0.7.0-r1. Si nécessaire, depuis une installation Gradle 8.9 : gradle wrapper --gradle-version 8.9. Le wrapper JAR n'est pas livré ; il est possible de réutiliser les fichiers wrapper de ton précédent projet s'ils correspondent à Gradle 8.9. Ne pas écraser le nouveau app/build.gradle ni les nouvelles sources. Synchroniser puis Run sur l'émulateur / Fold 5.
Le même moteur Java est embarqué dans les dix dossiers locaux ; aucune autre archive nécessaire. Deux WAV de référence inclus.

## Tester
1. Charger les deux bols préexistants : lecture, mesures, graphiques en dB ou linéaire, autres modèles, A/B et export historique.
2. Bouton « Créer un son mathématique » : choisir la fréquence, durée, enveloppe, trémolo et une famille. Cliquer « Appliquer le modèle aux composantes » pour mettre à jour les lignes, ou éditer manuellement ratio ; amplitude ; phase. « Générer » calcule un WAV. Écouter, exporter le WAV/paramètres, ou analyser dans Son 1 ou 2.
3. Sur un son chargé, ouvrir « Atelier Fourier ». Choisir position/canal ; décomposer. Choisir le pic ou saisir un bin (1–8191), régler gain et phase puis « Appliquer ». Isoler un bin, restituer la fenêtre originale ou modifiée, ou reconstruire le canal entier. Les auditions locales sont répétées et normalisées, les WAV bruts ne le sont pas (gain de protection si surcharge). Le canal entier est mono, le canal choisi est explicite.
4. Tester le preset de bol amorti et un preset nombre d'or contre harmoniques entières : mêmes fréquence/durée, écouter sans supposer de résultat esthétique. Le son créé peut être comparé à un autre son par A/B.
5. Exporter le WAV et les paramètres ; les fichiers temporaires restent privés jusqu'à l'export. Retour au laboratoire ou analyse dans les slots. La source importée reste intacte.

Les réglages et résultats de l'atelier non exportés ne sont pas persistants après fermeture de l'activité. Le moteur ne synthétise ni mélodie existante ni voix ; il crée des sons à partir de formules. Le modèle de bol est expérimental.
[Documentation mathématique](docs/models/fourier-synthese/README.md) · [Guide des indicateurs](docs/GUIDE-INDICATEURS.md) · [Historique 0.7](README-V0.7.md).

Validation : lire reports/VALIDATION-V8.md. Le SDK Android/Gradle ne sont pas disponibles ici ; aucun APK ni test sur appareil n'est revendiqué pour cette nouvelle version.
