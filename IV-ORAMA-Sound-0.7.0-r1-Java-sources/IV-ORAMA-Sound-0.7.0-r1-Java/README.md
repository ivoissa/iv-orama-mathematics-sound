# Distribution autonome Java — révision r1

Ouvrir cette racine et son pom.xml dans IntelliJ IDEA (ou utiliser Maven en terminal). Ce ZIP ne nécessite pas Android Studio, Android SDK ou Gradle. Le moteur, les dix modules, les tests, les données et le CLI sont présents. L'interface graphique Android est livrée dans le ZIP Android distinct ; le Java pur fournit le CLI et le laboratoire en bibliothèque, pas une GUI desktop.

Correction r1 : export JSON UTF-8 via Files.write avec CREATE_NEW conservé. Sous Windows : scripts\validate.cmd puis scripts\analyze.cmd avec deux arguments ; les sorties doivent être nouvelles. Voir reports/VALIDATION-R1.md.

# IV-ORAMA Sound — 0.7.0

Laboratoire mathématique et d’analyse acoustique, sans LLM ni réseau neuronal. V0.7 : logique de laboratoire Java et candidat source Android pour l’import, l’écoute des WAV existants, les mesures expliquées et les évaluations A/B. APK non construit ici ; aucune synthèse musicale.

## Architecture Maven

| Module | Contenu |
|---|---|
| core | Contrôles numériques, paramètres d'expérience |
| math | Oscillations : période, phase, pulsation |
| acoustics | Rapports, harmoniques théoriques, enveloppe exponentielle, RMS temporel et ajustement local |
| spectral | FFT radix-2, spectre moyenné, pics interpolés et comparaison multirésolution |
| harmony | Indicateur expérimental de proximité rationnelle et relations entre pics observés |
| pattern | Fibonacci exact, φ, nombres premiers, zêta réelle, symétrie et témoins reproductibles |
| entropy | Shannon, graphes dirigés, Markov empirique et témoins d’ordre |
| evaluation | Composite acoustique, critères, seuils, ablation, sensibilité et comparaison |
| lab | Import borné, essai A/B, export CSV, pondération |
| experiment | Lecteur WAV, configuration stricte, rapport JSON, CLI et tests |

Les modules centraux ne dépendent ni d'Android ni de Java Sound. La V0.6.0 préserve le découplage prévu pour Android et les futures interfaces.

## Compiler et tester

JDK complet recommandé (Java 21, cible 17), Maven 3.9+ :
```sh
mvn clean verify
```
JUnit 5 : les 178 cas du moteur et les 21 cas du laboratoire de la suite `ValidationSuite` sont exposés comme tests dynamiques. Build Maven non exécuté dans l'environnement de livraison (Maven absent). L'exécution réellement vérifiée hors ligne, avec le module javac disponible :
```sh
sh scripts/validate.sh
```
Le script sépare les dix modules et recrée les classes. Avec un JDK complet et ct.sym il utilise --release 17 ; sinon -source 17 -target 17 avec avertissement (API Java 17 non certifiée). La JVM de livraison était Java 21.

## Exécuter un essai d’analyse

Après compilation hors ligne, depuis la racine :
```sh
sh scripts/analyze.sh data/reference/ORAMA-Bol-Tibetain-Frappe-IA.wav reports/essai-01.json
sh scripts/analyze.sh data/reference/ORAMA-Bol-Tibetain-Continu-IA.wav reports/essai-02.json
```
Les fichiers de sortie doivent être nouveaux. Config : config/experiment.yml, sous-ensemble YAML plat (cinq clés entières obligatoires, commentaires permis, clés inconnues/dupliquées rejetées). La graine est réservée : aucun modèle aléatoire actuellement. FFT Hann périodique 16 384, pas 8 192, moyenne en puissance des fenêtres entières et des canaux ; courte entrée complétée par zéros. Dernière fraction non pleine ignorée, déclarée dans le rapport. Pas de suppression du continu avant fenêtrage ; bin DC exclu du calcul des fractions, une composante DC peut fuir dans le premier bin. La partie spectrum historique conserve les centres de bins. Les estimations interpolées (sub-bin) figurent séparément dans advanced ; pas de détection de fondamentale.

Fichiers acceptés : RIFF/WAVE PCM16 little endian 1–8 canaux, max 32 Mio par défaut, pas de WAVE extensible ou MP3. Les sources restent inchangées. Niveau RMS et crête en dBFS (null pour silence digital), nombre d'échantillons pleine échelle (pas une preuve exhaustive d'écrêtage), SHA-256 et résultats FFT documentés. Les pics sont des bins locaux distincts, pas nécessairement des modes physiques indépendants. Une fraction de puissance de bin n'est pas la puissance totale d'un partiel.

## Documentation et résultats

- [Spécification de référence](docs/SPECIFICATION.md), copie de la version initiale.
- [Oscillations et π](docs/models/oscillation-pi/README.md)
- [Fourier et harmoniques](docs/models/fourier-harmoniques/README.md)
- [Exponentielle et e](docs/models/exponentielle-e/README.md)
- [Rapports et consonance](docs/models/rapports-pythagoriciens/README.md)
- [Géométrie, Fibonacci et φ](docs/models/geometrie-fibonacci-phi/README.md)
- [Nombres premiers et zêta réelle](docs/models/arithmetique-premiers-zeta/README.md)
- [Psychoacoustique](docs/models/psychoacoustique/README.md)
- [Shannon](docs/models/entropie-shannon/README.md), [graphes](docs/models/graphes/README.md), [Markov](docs/models/markov/README.md)
- [Fractales](docs/models/fractales/README.md), [chaos](docs/models/chaos/README.md), [STFT](docs/models/evolution-spectrale/README.md)
- [Hybride ORAMA](docs/models/hybride-orama/README.md), [index](docs/models/INDEX.md), [protocole d’écoute](docs/PROTOCOLE-ECOUTE.md).
- [Rapport de validation](reports/RAPPORT-VALIDATION.md), les journaux réels et les deux JSON.
- Vérifications indépendantes facultatives (Python + NumPy) : python3 scripts/verify_numpy.py et python3 scripts/verify_v2_numpy.py ; python3 scripts/verify_v3_reference.py ; python3 scripts/verify_v4_reference.py ; python3 scripts/verify_v5_reference.py ; python3 scripts/verify_v6_reference.py
- [Historique](CHANGELOG.md)

Les deux WAV sont des effets sonores générés par IA, non mesurés sur un bol physique ; les résultats ne valident donc pas l'acoustique d'un vrai bol. Les fichiers sont inclus uniquement pour servir de références expérimentales reproductibles. L'indice rationnel est un proxy mathématique non calibré ; aucune note OSCI n'est calculée.

Prochaines étapes : compilation et recette sur téléphone Android, corpus varié, calibration perceptive, puis OSCI validé.


## Nouveautés V0.2.0

- config/advanced.yml : fenêtres RMS de 100 ms, seuil relatif de décroissance −35 dB, baisse minimale 10 dB, R² minimal 0,85, au moins 6 blocs complets ; seuil de pic −40 dB et séparation de 5 bins. Le script analyze.sh utilise les deux YAML. Le CLI historique à 3 arguments utilise les paramètres avancés par défaut ; un 4e argument permet leur surcharge.
- Le rapport JSON passe en schemaVersion 2 ; la section spectrum et les niveaux historiques sont conservés sans changement sur les deux WAV. La section advanced ajoute les blocs RMS (fin partielle comprise), le diagnostic de décroissance, les candidats spectraux et les rapports entre pics.
- L'ajustement est limité aux blocs complets contigus à partir du maximum RMS, jusqu'au seuil de coupure. R² en espace logarithmique : mesure descriptive, sans intervalle de confiance ni identification de loi physique. En cas de rejet : acceptedLambdaPerSecond=null ; le candidat et les diagnostics restent visibles si calculables.
- La comparaison porte sur N/2, N, 2N si dans [64,65536] ; stabilité indicative si l'écart maximal des pics dominants interpolés est inférieur ou égal au plus large bin. Les fenêtres complétées par zéros ne comptent pas dans cette comparaison.
- Pics raffinés : interpolation quadratique du log de trois bins, lorsque valide ; exclusion de DC et premier bin, rejet des pics faibles et séparation d'au moins cinq bins. La somme locale ±2 bins caractérise une zone du spectre, non un mode physique isolé. Le seuil et l'écart sont configurables.
- Relations : référence = plus fort candidat affiné, pas fondamentale ; ratio ordonné max/min, repliement dans [1,2], nombre d'octaves retirées conservé. Proxy non calibré, paramétrage rationnel 16/10 cents déclaré dans le rapport. Pas d'OSCI.

**Limites opérationnelles :** analyse WAV en mémoire et maximum 100 000 blocs RMS ; si la limite est dépassée, augmenter rmsBlockSeconds. L'écart entre résolutions n'est pas une incertitude métrologique. Pas de mesure psychoacoustique de rugosité ni de véritable séparation modale. Le projet reste expérimental.

## Nouveautés V0.3.0

- Module pattern indépendant. FibonacciModel (entiers exacts), GoldenRatioModel, PrimeModel, ZetaRealModel, SymmetryAnalyzer, RatioControlAnalyzer et SymmetryControlAnalyzer.
- config/pattern.yml : n=2..12 pour les rapports Fibonacci, premiers ≤31, 999 témoins, seed 73. Les références sont fixées avant comparaison ; aucun réglage après observation.
- Comparaison descriptive des ratios observés rabattus dans [1,2] : moyenne des distances absolues en cents à la référence la plus proche. Contrôles appariés log-uniformes sur une octave via java.util.Random ; le même tirage est réutilisé pour chaque famille. Aucun contrôle si moins de deux ratios.
- Symétrie miroir RMS : S=1−Σ|a−b|/Σ(a+b) sur blocs complets ; bloc central impair exclu. Permutations Fisher–Yates de la distribution RMS originale ; seed indépendant dérivé par XOR 0x5DEECE66D. Pas de score en l'absence d'énergie miroir, ni contrôle pour une amplitude constante ou un budget dépassé.
- Résumés de témoins : moyenne, quantiles d'ordre 5 et 95 %, fraction de queue descriptive (1 + nombre de témoins au moins aussi proches)/(1 + nombre de témoins valides). Pour la symétrie, queue supérieure. Tolérance d'égalité 1e-10. Cette fraction n'est pas une p-value confirmatoire.
- ζ(2) : somme de Dirichlet et encadrement théorique du reste, sans indicateur acoustique ; domaine réel s>1 seulement.
- JSON schemaVersion 3, section pattern ajoutée. Les champs et données V0.2.0 (hors métadonnées de version et texte de statut OSCI) sont identiques sur nos deux WAV. CLI à 3/4 arguments préservé ; le 5e argument facultatif est pattern.yml. Le script analyze.sh utilise automatiquement les trois fichiers YAML.
- Les deux sons ont quatre ratios observés chacun et ne montrent pas une distance moyenne à φ, Fibonacci ou aux rapports premiers inférieure à la moyenne des témoins choisis. Le contrôle n'est pas une population d'acoustique physique ; ce résultat limité n'écarte pas une hypothèse générale.

Validation indépendante : le script Python verify_v3_reference.py reconstitue la séquence du générateur Java seedé (LCG 48 bits spécifié) et reproduit distances, quantiles, queues et permutations. Aucun OSCI, aucune génération ou lecture audio n'est réalisée dans le code livré.

## Nouveautés V0.4.0

La phase psychoacoustique proposée V0.3.1 est intégrée à la V0.4.0. Quatre nouveaux indicateurs : harmonicité par ajustement de grille, rugosité proxy normalisée, candidats de battements, centroïde/dispersion des pics. Les fractions de puissance des bandes retenues, et notamment la couverture hors pic dominant, sont documentées ; pas d'OSCI ni de note de beauté. Ingrédients psychoacoustiques documentés dans le README dédié ; adaptation d'un noyau de type Sethares, pas d'implémentation validée de son modèle complet.

Le module entropy caractérise les niveaux RMS relatifs (4 états) et leur ordre : entropy marginale de Shannon, matrice des transitions, graphe dirigé, entropie conditionnelle de premier ordre, 199 permutations de l'ordre des mêmes états. Un état non visité conserve des probabilités null, pas de ligne inventée. Silence, absence de blocs et budget dépassé sont explicitement signalés. Les niveaux ne sont pas des notes musicales.

config/perception-info.yml contient les paramètres, seed et budget. Le script analyze.sh utilise les quatre YAML. Le CLI historique 3–5 arguments reste accepté ; le 6e argument est perception-info.yml. JSON schemaVersion 4 ajoute perceptionInfo sans modifier les données analytiques historiques des deux WAV. Tous les contrôles V0.3 sont conservés. Ne pas traiter les fractions de queue comme des p-values confirmatoires.

Les deux spectres artificiels correspondent à des grilles candidates distinctes. La fraction ajustée hors pic dominant est d'environ 3,03% (frappé) et 69,44% (continu). Les entropies conditionnelles sont inférieures à leurs témoins mélangés ; la persistance temporelle n'est cependant pas une preuve d'harmonie.

Pas d'évaluation auditive humaine, pas de validation sur un bol physique. Les modèles fractal, chaos et hybride global restent à implémenter. Calibration OSCI requise.

## Nouveautés V0.5.0

- Modèles fractals et de dynamique dans pattern : dimension de Higuchi à échelles finies, entropie ordinale (égalité exclue avec tolérance relative), récurrence de vecteurs retardés et référence scalaire logistique. La logistique produit uniquement les moyennes numériques de Lyapunov de deux modèles définis, jamais un son ni un score de chaos acoustique.
- 199 permutations des blocs RMS (seed 113) pour les témoins dimension/entropie ordinale ; moyenne, quantiles 5/95 %, fraction de queue inférieure descriptive +1. Pas de preuve de fractalité ni de chaos. Le seuil de budget fait l'objet d'un statut explicite.
- TimeSpectralAnalyzer : STFT de données PCM existantes (Hann, 8192 points, pas 4096 par défaut), fréquence de bin, centroïde, dispersion, entropie spectrale, flux de distance de variation totale. Seuil actif de puissance −40 dB relatif au maximum du fichier, fenêtres entières, flux entre fenêtres adjacentes actives seulement.
- config/dynamics.yml ; le CLI historique accepte toujours 3 à 6 arguments ; 7e argument facultatif pour la nouvelle config. scripts/analyze.sh utilise les cinq configurations YAML.
- JSON schemaVersion 5 et section dynamics, autres champs analytiques de V0.4.0 conservés.
- Script Python/NumPy verify_v5_reference.py : vérifie intégralement les fenêtres et métriques actives, les descripteurs RMS, les permutations exact-seed, les références logistiques et la non-régression.
- Les tests sur les deux références WAV réutilisent un résultat mémorisé pour les assertions de caractéristiques afin d'éviter les FFT redondantes. Le contrôle de déterminisme lance réellement une nouvelle analyse.

Aucune note OSCI n'est encore produite. Le modèle hybride ne sera pas considéré validé sans une confrontation indépendante à l'écoute. Android n'est pas implémenté.


## Nouveautés V0.6.0

- Module evaluation pur Java : deux critères seulement (harmonicité hors pic dominant, inverse du proxy de rugosité), poids égaux par défaut ; le composite reste exploratoire. Les autres descripteurs sont conservés sans orientation favorable arbitraire.
- JSON schemaVersion 6 : section hybrid, valeurs brutes, contributions, couverture, bornes de sensibilité aux poids, ablation. OSCI reste null. Les rapports antérieurs sont conservés.
- Seuils de couverture 80 % (pics retenus) et 1 % (puissance hors pic dominant) de la puissance totale non DC. Le profil alternatif relâche ce dernier seuil à 0,1 % pour étudier la sensibilité ; aucun réglage après préférence humaine.
- config/hybrid.yml ; CLI historique 3 à 7 arguments toujours accepté, 8e argument facultatif pour le profil. Le script analyze.sh charge le profil par défaut. Pour le profil alternatif, appeler le CLI avec config/hybrid-sensitivity.yml en dernier argument. Les rapports de sensibilité sont fournis.
- Tests : 154 hérités, 24 nouveaux ; contrôle Python de la formule, des bornes, des contributions, des seuils et de la non-régression.
- Protocole d'écoute et CSV vide : aucune préférence inventée ; l'application Android et la calibration restent à réaliser.


## Nouveautés V0.7.0
- Application Android (ZIP autonome distinct), AGP 8.7.3, Gradle 8.9, API 34–35, Java 17 ; interface native sans dépendances de UI externes.
- [Guide pédagogique des indicateurs](docs/GUIDE-INDICATEURS.md) : distinction des paramètres d’évaluation, des descripteurs et des notes d'écoute.
- Module lab : import borné, copies privées byte-identiques, lecture de fichiers existants (adaptateur Android), ordre A/B aléatoire, écoute complète avant vote, notes 1–7 ou indéterminé, conservation CSV atomique avant révélation, repondération sans changement de son.
- 4 rapports V0.6 (deux profils sur deux sources) reproduits à l'identique hors engineVersion. Schéma JSON 6 inchangé.
- 178 tests moteur + 21 tests lab, tous passés hors ligne. L'interface Android n'a pas été compilée ni exécutée faute de SDK/Gradle ; pas d'APK livré. Recette Android fournie.
