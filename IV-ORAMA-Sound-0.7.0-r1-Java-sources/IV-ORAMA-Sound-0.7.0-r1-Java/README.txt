Distribution Java autonome 0.7.0-r1. Voir README.md.
IV-ORAMA Sound 0.7.0 — Laboratoire mathématique et acoustique
===========================================================
Objectif : étudier explicitement des propriétés acoustiques et structurelles.
Cette version analyse des fichiers existants, sans composition ni rendu audio.
Nouvelle analyse RMS, ajustement de décroissance et FFT multirésolution avec pics interpolés.
Paramètres avancés modifiables dans config/advanced.yml ; rapport JSON schéma 6.
199 tests hors ligne réussis ; contrôles indépendants NumPy sur deux WAV.

Nouveauté : Fibonacci, phi, premiers, zêta réelle et symétrie, avec témoins.
Nouvelle étape : Higuchi, entropie ordinale, récurrence, référence logistique et STFT.
Précédemment : harmonicité, proxy de rugosité, candidats de battements,
Shannon, graphes dirigés et Markov empirique. Pas d’OSCI calibré.
Modules : evaluation (hybride explicable), entropy, pattern, core (validation), math (oscillations), acoustics (rapports,
harmoniques, exponentielle), spectral (FFT), harmony (proxy rationnel),
experiment (WAV, configuration, CLI, rapports et tests).

Compilation recommandée : JDK 21 complet, cible 17, Maven : mvn clean verify
Non exécutée ici : Maven absent.
Validation hors ligne : sh scripts/validate.sh
Analyse après compilation :
  sh scripts/analyze.sh data/reference/ORAMA-Bol-Tibetain-Continu-IA.wav reports/essai.json
Le fichier de sortie doit être nouveau. Les paramètres sont dans config/experiment.yml.
Les rapports contiennent les unités, SHA-256, niveaux, paramètres FFT et pics.
Documentation : docs/models/ (un README par modèle), docs/SPECIFICATION.md,
reports/RAPPORT-VALIDATION.md et CHANGELOG.md.
Deux WAV générés par IA sont inclus ; ce ne sont pas des mesures de bol physique.
Composite expérimental : H et inverse de rugosité, avec couverture, ablation et sensibilité.
OSCI calibré non implémenté. Application Android dans le ZIP distinct ; pas d’APK vérifié.
Guide pédagogique : docs/GUIDE-INDICATEURS.md. Aucune conclusion sur la beauté musicale.
