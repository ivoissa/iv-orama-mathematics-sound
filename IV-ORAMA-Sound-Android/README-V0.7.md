# Distribution autonome Android — révision r1

Correction de la compilation source : export JSON UTF-8 via Files.write, sans changement des calculs et avec CREATE_NEW conservé. Ne pas ajouter les modules Maven dans settings.gradle : le sourceSets de app les charge.

Consulter reports/VALIDATION-R1.md pour le nouveau contrôle.

# ORAMA Sound Lab — Android 0.7.0 (candidat source)

Application Android native en Java, destinée au laboratoire d'écoute et d'analyse du projet. Elle embarque les mêmes sources Java que la distribution Maven ; pas de réimplémentation des moteurs, pas de réseau neuronal, pas de synthèse musicale, aucune permission Internet du manifeste. Les deux WAV IA de référence sont embarqués pour les essais.

## Compilation sur poste équipé

Le projet Android est autonome : les dix modules Java et les références WAV sont inclus à la racine de cette distribution. Décompresser le ZIP complet. Prérequis : SDK Android 35, outils de compilation Android, JDK 17, Gradle 8.9 et accès aux dépôts Google/Maven Central au premier build. Plugin Android Gradle 8.7.3 fixé ; ce n'est pas une affirmation de dernière version. minSdk 34 (Android 14), targetSdk 35 ; cible adaptée au Fold de l'utilisateur, non testée sur cet appareil.

- Dans Android Studio, ouvrir le dossier qui contient settings.gradle (la racine de cette distribution), choisir le JDK 17 et une distribution locale Gradle 8.9. Installer le SDK demandé, synchroniser puis Build > Build APK(s). Aucun wrapper JAR n'est fourni : il n'est pas disponible dans l'environnement de livraison. Avec Gradle 8.9 déjà installé, vous pouvez créer les fichiers wrapper avec gradle wrapper --gradle-version 8.9.
- Ou depuis la racine avec Gradle 8.9 installé : `gradle :app:assembleDebug :app:lintDebug`.
- APK attendu après succès réel : app/build/outputs/apk/debug/app-debug.apk. Il n'est pas présent dans cette livraison.
- Connecter le téléphone en USB ou utiliser l'émulateur ; `adb install -r app/build/outputs/apk/debug/app-debug.apk` après compilation. Le build debug n'est pas signé pour distribution publique.

Références : [compatibilité Gradle/AGP](https://developer.android.com/build/releases/about-agp?authuser=89), [API MediaPlayer](https://developer.android.com/reference/android/media/MediaPlayer.html).

## Utilisation

1. Charger les deux bols de référence (IA) ou importer vos WAV avec le sélecteur système. Le moteur lit la copie privée, l'original n'est jamais réécrit.
2. Écouter à volume confortable. Les lectures utilisent MediaPlayer sur les fichiers existants, sans synthèse ; gain linéaire fixe 0,5 dans les deux modes. Le volume du téléphone reste sous votre contrôle.
3. En laboratoire : visualiser les pics mesurés (échelle de fréquence logarithmique), consulter les explications, modifier le poids de l'harmonicité entre 5 et 95 %. Le poids de la douceur est le complément. Ce curseur ne modifie pas le WAV ; la section analytique reste au profil 50/50 dans l'export JSON.
4. Mode A/B : choisir deux fichiers différents, laisser terminer les deux lectures, noter séparément les cinq dimensions sur 1–7 ou choisir Indéterminé, puis choisir A/B/Égalité/Indéterminé. La révélation suit l'enregistrement local atomique du CSV. Le CSV contient hashes, ordre des lectures terminées, durée, RMS, configuration de référence et notes ; aucun nom en clair. Les fichiers sont anonymisés à l'écran mais vous connaissez les sources sélectionnées : ce n'est pas un double aveugle.
5. Exporter le CSV par le sélecteur de destination. Les sessions clôturées restent dans le stockage privé de l'application et sont réexportables après relance. Les clips et sessions en cours ne sont pas restaurés après destruction du processus ; les clips utilisent le cache privé. Désinstallation = perte des données privées non exportées.
6. Annulation de l'analyse : résultat ignoré et copie nettoyée après fin du calcul ou retour du fournisseur ; pas d'arrêt instantané garanti d'une FFT ou d'un flux bloqué.

Limites : PCM16 WAV RIFF mono/stéréo 8–48 kHz, max 16 Mio et 60 s ; pas MP3, WAVE extensible ou autres formats dans ce prototype. Niveaux/durées non normalisés : comparaison exploratoire, gain et volume perçu ne sont pas équivalents. Le composite n'est pas validé et il peut être indéterminé. Android n'a pas été compilé ni exécuté ici (SDK/Gradle/emulateur absents).

## Recette Android à exécuter
- Synchroniser/assembler et exécuter lint ; aucune permission réseau/stockage large ; vérifier compatibilité API.
- Sur téléphone fermé puis déplié, mode portrait/paysage : contenu défilant, marges de barres, libellés, curseur et accès au transport.
- Charger les deux références, comparer mesures au rapport de référence (39,98 et indéterminé au profil standard), lecture complète, pause/reprise, arrêt, changement d'application et perte de focus audio ; aucun son ne doit continuer en arrière-plan.
- Importer un WAV autorisé et essayer fichier invalide, format non pris en charge, trop long, annulation du sélecteur/import.
- A/B : vérifier absence des noms, scores et préférences préremplies ; abandonner un essai, puis réaliser un essai sans finir les sons (vote bloqué). Finir les deux, noter et choisir la préférence, enregistrer, révéler, exporter et rouvrir le CSV. Relancer l'application et réexporter.
- Vérifier export JSON, import remplacé, erreur de destination, et absence de modification SHA-256 du WAV source.
- Tester avec TalkBack, niveaux de police élevés et perte de processus. Les tests Android ne sont pas revendiqués comme réussis dans cette version.
