# IV-ORAMA Sound 0.7.0 — Rapport de validation
24 décembre 2026

## Apport
Candidat source de l'application Android ORAMA Sound Lab et dixième module Maven lab (Java pur), sans modification des algorithmes mathématiques. Import de WAV existants, extraction des mêmes mesures, affichage de pics spectraux, explications pédagogiques, poids d'harmonicité 5–95 %, écoute A/B simple aveugle avec CSV local avant révélation. Pas de nouvelle synthèse audio, pas de nouveau WAV, pas de note OSCI calibrée.

## Résultats effectivement exécutés
- 178 tests moteur hérités et 21 nouveaux tests du module lab : **199/199**, zéro échec. Compilation hors ligne par module sur OpenJDK 21, syntaxe et bytecode cible Java 17. Maven/JUnit et linkage des API Java 17 non certifiés (Maven et ct.sym absents).
- Le test d'import lit les deux WAV IA de référence, compare la copie octet par octet aux sources et calcule les vrais rapports. Les tests ne créent pas de musique et n'utilisent pas de notes d'écoute réelles.
- Rejets : fichier illisible, flux absent, budget 16 Mio, interruption avec nettoyage ; A/B : fichiers identiques refusés, permutation déterministe dans le test, non-révélation avant vote, deux fins de lecture nécessaires, notes bornées, CSV avec colonnes cohérentes et champs vides, pas de nom d'origine, impossibilité de voter deux fois, erreur de persistance sans révélation.
- Le contrôle de pondération vérifie 50/50, changement du composite sans altération du fichier, données manquantes toujours indéterminées, rejet des poids hors limites.
- Les quatre rapports de V0.6 (bol frappé/continu, profil standard/sensibilité) sont recalculés. Tous les champs sont identiques sauf engineVersion passé à 0.7.0. SHA-256 des fichiers préservés. Vérification indépendante Python V6 et régression V7 réussies.
- Deux fichiers Java Android analysés syntaxiquement par le parseur javac (pas de résolution des symboles Android). Manifeste, ressources et POM XML analysés ; dix arbres de sources référencés, aucune permission déclarée au manifeste.

## État Android — distinction importante
L'environnement ne possède ni SDK Android, ni Gradle, ni adb, ni émulateur. **Aucun APK n'a été construit, ni installé ; aucune compilation Android, lint Android, lecture sur appareil ni validation visuelle n'a été effectuée.** Le code source natif est fourni avec build Gradle, SDK cible 35, minSdk 34 et recette manuelle. L'application n'est donc pas encore certifiée fonctionnelle sur un téléphone. La logique métier est éprouvée sur JDK, les événements de lecture sont simulés dans les tests de cette logique. Les tests Android sont la prochaine étape.

## Choix et limites
- L'application est volontairement limitée à PCM16 RIFF mono/stéréo 8–48 kHz, 16 Mio et 60 s pour maîtriser le coût de l'analyse en mémoire. Les WAV IA sont inclus. Aucune permission Internet ou stockage large.
- L'ordre de deux stimuli choisis est masqué, pas la connaissance des sources par l'auditeur. Pas de double aveugle ; gain numérique fixe 0,5, niveaux/durées et volume perçu non égalisés. Les préférences sont des notes personnelles, non des résultats de validation confirmatoire.
- Le composite standard demeure 39,9757/100 pour le bol frappé et indéterminé pour le continu. Le curseur modifie la pondération seulement, ne modifie ni son ni données de référence. Export JSON au profil de référence ; les poids transitoires ne sont pas sauvegardés.
- Seuils et pondérations arbitraires de recherche, pas de preuve de beauté. Guide pédagogique et README de chacun des modèles conservés.
- Import/analyse en tâche de fond ; annulation différée jusqu'au retour du calcul/fournisseur. WAV copiés en cache privé (non restaurés après destruction du processus), sessions terminées en fichier privé et exportables. Aucun vote partiel n'est enregistré. Les fichiers sources restent inchangés.

## Suite
Compiler sur poste équipé (Android Studio, Gradle 8.9, JDK 17, SDK 35), exécuter lint, installer APK debug sur le Fold et valider les parcours d'import/lecture/annulation/A-B/export selon android-app/README.md. Puis seulement collecter des votes réels avant toute calibration de l'OSCI, et éprouver les indicateurs sur un corpus varié.
