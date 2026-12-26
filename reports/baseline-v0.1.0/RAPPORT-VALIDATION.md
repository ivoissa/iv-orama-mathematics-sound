# IV-ORAMA Sound 0.1.0 — Rapport de validation

**Date :** 24 décembre 2026  
**Périmètre :** V0.1.0, fondations mathématiques et analyse acoustique sur deux références artificielles. Aucune synthèse de musique, lecture Android ou implémentation OSCI.

## 1. Résultat des tests

| Famille | Cas passés | Échecs |
|---|---:|---:|
| Oscillation et validation de phase | 6 | 0 |
| Rapports de fréquence | 5 | 0 |
| Harmoniques théoriques | 3 | 0 |
| Exponentielle | 4 | 0 |
| Proxy rationnel | 3 | 0 |
| FFT | 3 | 0 |
| Spectre | 3 | 0 |
| Configuration | 2 | 0 |
| WAV | 3 | 0 |
| Références, déterminisme et rapport | 4 | 0 |
| **Total** | **36** | **0** |

Le détail des cas et leur statut figurent dans tests.log. Le test du proxy rationnel parcourt 1 001 rapports dans [1,2]. La FFT complexe a aussi été comparée à une DFT directe sur une petite série numérique.

## 2. Compilation et reproductibilité

- OpenJDK runtime 21.0.13.1 ; module jdk.compiler installé.
- Six modules compilés séparément avec leurs dépendances, -source 17 -target 17 et contrôles lint (hors avertissement options). Les 21 fichiers .class ont la version majeure 61 (Java 17).
- ct.sym absent : --release 17 non supporté dans cet environnement. Compatibilité API et exécution sur JDK 17 non certifiées.
- Sept POM XML valides ; Maven et JUnit 5 non exécutés (Maven absent). L’adaptateur JUnit réutilise exactement les mêmes 36 cas que l’exécuteur hors ligne. À valider sous Maven et JDK complet.
- Deux analyses CLI exécutées de nouveau, rapports JSON identiques octet pour octet ; données d'entrée identiques aux WAV sauvegardés (comparaison binaire, SHA-256).
- L'analyse est déterministe, aucun aléa utilisé (seed réservé).
- Pas de benchmark de performance ni de mesure Android.

## 3. Analyse effective des deux sons

**Sources :** deux effets de bol tibétain générés par IA, non mesurés sur un bol acoustique physique. Original WAV PCM16, stéréo, 48 kHz, pas de réencodage ni normalisation.

| Indicateur | Bol frappé | Bol continu |
|---|---:|---:|
| Durée, s | 30 | 40 |
| Trames | 1 440 000 | 1 920 000 |
| Crête, dBFS | -24,98 | -19,66 |
| RMS, dBFS | -51,39 | -33,33 |
| Échantillons pleine échelle | 0 | 0 |
| Pic spectral principal, Hz (centre de bin) | 1447,27 | 928,71 |
| Deuxième pic, Hz (centre de bin) | 213,87 | 1851,56 |
| Fraction de puissance du bin principal, hors DC | 40,58 % | 43,34 % |
| Fenêtres par canal | 174 | 233 |
| Trames finales hors fenêtres complètes | 6400 | 3072 |

Pics classés par puissance du bin local (Hz, valeurs arrondies à deux décimales) :
- Frappé : 1447,27 ; 213,87 ; 1500,00 ; 1599,61 ; 1400,39.
- Continu : 928,71 ; 1851,56 ; 999,02 ; 993,16 ; 1212,89.

FFT de 16 384 points, Hann périodique, pas de 8 192 trames, résolution 2,9296875 Hz/bin ; moyenne des puissances sur les fenêtres et canaux. Les valeurs sont des centres de bins, pas une précision métrologique de deux décimales, ni une identification garantie de modes distincts. Un pic dominant n'est pas nécessairement une fondamentale. Le pourcentage de puissance s'applique à un bin, pas à tout un partiel. Le RMS du bol frappé est nettement plus faible : présence d'une longue décroissance/zone calme possible, mais aucune enveloppe mesurée ni loi exponentielle ajustée à ce stade. Zéro échantillon à pleine échelle n'exclut pas toute distorsion.

### Contrôle indépendant

NumPy 2.3.5 (indépendant du moteur Java, script scripts/verify_numpy.py) relit les fichiers, calcule sa propre FFT et vérifie les cinq bins et leurs fractions de puissance, le niveau RMS, la crête et la puissance spectrale totale.

| Vérification | Frappé | Continu |
|---|---:|---:|
| 5 bins identiques | Oui | Oui |
| Puissance totale, erreur relative | 6,696 × 10⁻¹⁵ | 3,352 × 10⁻¹⁵ |
| Crête et RMS concordantes à 10⁻⁹ dB | Oui | Oui |

Ce contrôle valide la concordance numérique des implémentations sur ces entrées et paramètres, pas la qualité perceptive ni la fidélité acoustique des sons artificiels.

## 4. Limites et décisions

- Proxy de proximité rationnelle explicitement expérimental, pondération de simplicité arbitraire non calibrée. Aucune mesure psychoacoustique de rugosité ni OSCI.
- Pas de synthèse musicale, d'audio nouvellement rendu ni de reconstruction de son ; moteur analytique et lecteur de fichiers existants.
- Format d'entrée limité à RIFF/WAVE PCM16 classique (pas WAVE extensible ou MP3) ; limite de taille configurable, lecture en mémoire.
- Pas de suppression du continu, d'interpolation sub-bin ou de suivi dynamique des partiels ; analyse de spectre global uniquement.
- README P0 complets ; fiches des modèles P1/P2 réservées avec statut non implémenté.
- Aucun test d'écoute humaine ni validation du modèle acoustique physique. Le projet reste expérimental.

## 5. Étape suivante — V0.2.0

Obtenir au moins une référence réelle de bol frappé et frotté ; analyser l'évolution temporelle des amplitudes, séparer les partiels des lobes de fenêtre, comparer les paramètres FFT et vérifier l'intérêt des indicateurs de consonance. Exécuter Maven/JUnit avec un JDK complet et valider sur une JVM Java 17 avant de certifier la compatibilité.
