# Oscillations et π — V0.1.0

**But.** Décrire les caractéristiques temporelles d'une oscillation périodique sans produire de flux audio. Le modèle permet notamment de vérifier qu'une fréquence est compatible avec un échantillonnage donné.

**Mathématiques.** Pour une fréquence f positive (Hz), la période T = 1/f (s), la pulsation ω = 2πf (rad/s). L'incrément de phase théorique par échantillon vaut 2πf/fs, avec fs le taux d'échantillonnage (Hz). La phase est ramenée à l'intervalle autour de zéro par le reste IEEE modulo 2π.

**Code.** OscillationModel, module math. Entrées : fréquence et phase en radians. Sorties : période, pulsation, phase normalisée et incrément. La fréquence doit être finie et strictement positive ; sa période et sa pulsation également représentables. La méthode phaseIncrement vérifie f < fs/2. Le modèle ne fixe pas une fréquence musicale par défaut.

**Validation.** Les tests période à 440 Hz, pulsation à 1 Hz, phase décalée de 2π et incrément à 12 kHz/48 kHz réussissent. Tests de NaN, fréquence nulle/négative, infini et Nyquist réussis (voir tests.log).

**Limites.** La condition de Nyquist sur une fréquence isolée n'est pas un système complet d'anti-aliasing. Ni la phase, ni une oscillation simple ne mesurent la consonance ou la beauté. Le modèle reste analytique ; aucun signal sonore n'est émis.

**Référence.** Définitions du mouvement harmonique simple et du théorème d'échantillonnage.
