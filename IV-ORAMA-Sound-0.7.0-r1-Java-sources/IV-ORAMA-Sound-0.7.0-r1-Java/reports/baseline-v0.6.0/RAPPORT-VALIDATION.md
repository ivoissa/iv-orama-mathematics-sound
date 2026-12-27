# IV-ORAMA Sound 0.6.0 — Rapport de validation
24 décembre 2026

## Objet
Première implémentation du moteur hybride explicable, en continuité de V0.5.0. Ce n'est pas une validation psychoacoustique ou un OSCI calibré. Les 14 fiches de modèles et le protocole d'écoute sont inclus. Neuf modules Java, 10 POM XML valides, 105 classes bytecode 61 vérifiées ; pas de dépendance numérique d’exécution externe.

## Exécution réelle
- Source extraite de l'archive V0.5.0, les deux WAV sont inchangés.
- Compilation hors ligne avec le module javac de JDK 21, classpath distinct par module, avertissements bloquants ; cible de syntaxe et bytecode Java 17. Maven et ct.sym absents : exécution Maven/JUnit et linkage des API sur JVM 17 non certifiés.
- ValidationSuite : **178/178**, 154 hérités (assertions de schéma actualisées), 24 nouveaux. Aucun échec. Les cas JUnit dynamiques exposent la même suite.
- Vérification indépendante Python/NumPy V1 à V5 : FFT, rapports, contrôles exact-seed, harmonie, rugosité, entropie, fractales et STFT, sans régression sur les deux références. V6 indépendant en Python : toutes les anciennes clés analytiques identiques, SHA256 des WAV, calcul des deux critères, des seuils, des contributions, de l'ablation et des bornes pour chacun des deux profils.
- Reproductibilité : nouvelle invocation CLI, JSON frappé identique octet pour octet.
- Journaux réels dans reports ; exécuter sh scripts/validate.sh, puis les scripts verify*.py (NumPy nécessaire pour certains).

## Paramètres expérimentaux
H : fraction de puissance ajustée à une grille entière parmi les pics hors dominant.
R : proxy de rugosité sur les pics du spectre moyenné.
Composite C = 100 × (wH + (1−w)(1−R)).
w = 0,5 par défaut, sans calibration. Deux critères requis ; en cas d'échec de garde-fou, pas d'imputation à zéro ni de renormalisation. Couverture minimale des pics retenus : 80 % de puissance non DC ; puissance hors dominant parmi ces pics : 1 % de puissance non DC totale. Fenêtre FFT complète obligatoire. Le profil de sensibilité diminue uniquement le seuil secondaire d'un facteur dix (0,1%). Ces seuils ne sont pas des lois perceptives.

## Résultats réels sur les deux références IA
| Indicateur | Bol frappé | Bol continu |
|---|---:|---:|
| Couverture du spectre par les pics candidats | 95,7049 % | 98,7738 % |
| Puissance non DC totale des candidats hors pic dominant | 24,4741 % | 0,5027 % |
| H, ajustement hors dominant (sur cette puissance secondaire) | 3,0259 % | 69,4444 % |
| Rugosité proxy R | 0,230745 | 0,216352 |
| Composite profil standard | 39,9757 / 100 | Non calculé |
| Composite profil de sensibilité | 39,9757 / 100 | 73,9046 / 100 |
| OSCI validé | null | null |

Le bol continu est dominé par un seul pic (98,2711 % de puissance non DC). Le profil standard refuse son composite car H s'appuie sur moins de 1 % de puissance secondaire. Le profil alternatif permet de quantifier l'incidence de ce garde-fou mais n'est pas automatiquement préférable. L'absence de composite n'est jamais un jugement défavorable sur le son. Les spectres sont ceux de fichiers artificiels de bol tibétain produits par IA, non de mesures d'un bol physique.

## Ablation et sensibilité
| Profil alternatif (comparabilité technique du composite) | Bol frappé | Bol continu |
|---|---:|---:|
| H seul (ablation de l'inverse de rugosité) | 3,0259 | 69,4444 |
| 1−R seul (ablation de l'harmonicité) | 76,9255 | 78,3648 |
| Pondération égale | 39,9757 | 73,9046 |
| Bornes pour tous poids convexes | [3,0259 ; 76,9255] | [69,4444 ; 78,3648] |

Pour le bol frappé, la forte amplitude de la plage de sensibilité montre combien le chiffre dépend du choix de poids. Avec le profil alternatif, les deux critères séparés favorisent mathématiquement le bol continu : l'écart vaut ~66,42 points pour H seul, ~1,44 point pour 1−R seul, ~33,93 points pour poids égaux. Le classement du composite dans ce cas particulier ne bascule pas avec le poids. Cela ne démontre ni une préférence humaine ni l'utilité indépendante de H et R. Leur redondance ne peut pas être estimée avec deux sons.

## Nature des nouveaux tests
- Calcul manuel 70/100 pour H=0,6, R=0,2, poids égaux ; 65/100 à w=0,75.
- Bornes 0/100, seuil inclusif, paramètres invalides/non finis, silence, données manquantes, fenêtre complétée par zéros, insuffisance de couverture et d'énergie secondaire.
- Contributions pondérées, deux ablations et bornes exactes de sensibilité.
- Dominance, égalité, non-comparabilité et bascule : H(A)=0,8, H(B)=0,5 ; l'inverse de rugosité de A=0,4, B=0,6 ; égalité à w=0,4 (cas numériques, pas des sons).
- Deux références WAV réelles du projet analysées, profil alternatif, schéma JSON et chargeur strict.

## Interprétation et suite
Aucun résultat d'écoute humaine n'a été collecté ; aucune qualité sonore ou beauté n'est démontrée. L'harmonicité n'est pas la consonance ressentie. La rugosité est un proxy, les pics agrégés peuvent être asynchrones. Le protocole d'écoute préconise des votes aveugles, notes distinctes de préférence/harmonie/douceur/cohérence/qualité, répétitions et validation sur corpus indépendant. Un CSV vierge prépare la collecte Android. Les constantes, Shannon, Markov, la géométrie, les fractales et les autres descripteurs ne sont pas affectés d'un poids arbitraire. Leur apport devra être comparé hors échantillon à des références plus simples. Prochaine étape proposée : Android Sound Lab de lecture de WAV existants et d'évaluation subjective, avant calibration OSCI.
