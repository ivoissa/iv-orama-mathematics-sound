# Protocole d'écoute — vers l'OSPI et l'application Android

## Objectif
Séparer les mesures du moteur (OSCI futur) et le jugement d'écoute (OSPI futur). Ne pas afficher les scores mathématiques avant les votes.

## Première session exploratoire
- Importer des fichiers WAV existants autorisés ; inclure les deux références artificielles de bol, puis des enregistrements physiques autorisés, d'autres timbres, des sons stables et variables.
- Présenter sous identifiants anonymes, dans un ordre aléatoire enregistré. En A/B : contrebalancer AB/BA, ne pas annoncer les modèles. Pour vérifier la fiabilité, répéter quelques extraits sans avertir du doublon.
- Même appareil, environnement, niveau de lecture confortable et comparable ; documenter le gain, le casque/haut-parleur et les durées. Le volume perçu est un facteur de confusion : contrôler autant que possible sans modifier les sources. Noter les écarts de niveau et durée ; ne pas supposer l'équivalence.
- Écouter avant de voter ; permettre la réécoute et l'option « indéterminé ». Ne pas proposer par défaut de préférence ni pénaliser une absence de vote.

## Dimensions distinctes (échelle ordinale 1–7)
1. Agrément global : très désagréable → très agréable.
2. Harmonie perçue : très dissonant → très consonant, ou indéterminé.
3. Douceur : très rugueux → très doux.
4. Cohérence dans le temps : très incohérent → très cohérent.
5. Qualité technique perçue : très dégradé → très propre.
6. Préférence A/B : A, B, égalité, indéterminé.
Ne pas agréger ces dimensions automatiquement. La préférence, l'harmonie et la qualité technique ne sont pas synonymes.
Le fichier data/evaluation/listening-template.csv est vide, prêt à recevoir de véritables réponses, aucune note fictive.

## Analyse future
Préenregistrer corpus, hypothèses, seuils et profil ; conserver une séparation par familles de sons et source/enregistrement entre calibration et vérification indépendante (ne pas répartir versions voisines du même son entre les deux). Examiner couverture/taux d'abstention et biais de sélection ; comparer à H seul, R seul, poids égaux, et à des références naïves. Pour des notes ordinales, utiliser notamment Spearman avec traitement des ex æquo ; pour A/B, exactitude sur préférences non indéterminées, avec taux de couverture. Estimer la variabilité inter/intra-auditeur, présenter les incertitudes en tenant compte des auditeurs et des sources. Tester redondance sur un corpus suffisamment varié, puis apport de chaque descripteur par ablation hors échantillon. Ne pas optimiser et déclarer la réussite sur les mêmes données. Deux sons et un seul auditeur ne suffisent pas à établir une loi générale.

## Contrat Android (à implémenter)
- Import par sélecteur de fichiers, lecture/pause/arrêt des WAV existants ; aucune permission réseau nécessaire pour l'analyse locale.
- Séparer mode Laboratoire (mesures et provenance) et mode Écoute aveugle (identifiants, A/B, notes, pas de score avant clôture).
- Analyse asynchrone hors thread UI, annulation et budget mémoire ; traitement des formats non pris en charge.
- Export de la session anonymisée : ID de protocole et de session, ordre, hash des sources, configuration moteur, notes, préférence et données manquantes explicites ; ne pas enregistrer d'identité nominative.
- Révéler les mesures après clôture, afficher les critères, couverture, refus et statut non calibré. Une mesure subjective reste séparée du composite.
