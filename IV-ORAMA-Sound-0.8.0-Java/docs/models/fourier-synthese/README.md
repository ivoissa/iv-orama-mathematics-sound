# Fourier inversible et synthèse additive — 0.8.0

## Deux FFT complémentaires
- Analyse historique : Hann périodique, moyenne de puissance sur plusieurs fenêtres, estimation de pics. Le spectre moyenné ne conserve pas les phases et ne peut pas restituer le fichier.
- Atelier local : une fenêtre rectangulaire de N=16384 échantillons, un canal choisi, complétée par zéros si nécessaire. Pour chaque indice k, fréquence fₖ=k·fₛ/N, amplitude Aₖ=2|Xₖ|/N pour les fréquences intérieures, phase arg(Xₖ). DC et Nyquist ont une normalisation 1/N. Pour un signal réel, X[N-k]=conj(X[k]).
- Modification : X′ₖ=gₖ·Xₖ·exp(i·θₖ), gain 0–4, angle relatif ±180° dans l'interface (±360° dans le moteur). La composante conjuguée est modifiée symétriquement. DC et Nyquist sont conservés sans édition. On peut isoler un bin intérieur ; un bin n'est pas forcément un mode acoustique physique.
- Inverse : x[n]=(1/N)Σ X[k] exp(i·2πkn/N). Sans édition, la fenêtre est restituée à l'erreur numérique près, puis ramenée à sa longueur originale.
- Canal entier : fenêtre sinus w[n]=sin(π(n+0,5)/N), pas N/2, extension nulle aux extrémités. Analyse, modification, inverse, pondération de synthèse par le même w et superposition. w²[n]+w²[n+N/2]=1 ; identité sans édition. Une édition de bin est appliquée à toutes les fenêtres : ce n'est pas une identification/séparation de sources et le résultat modifié diffère de la seule fenêtre rectangulaire.

## Synthèse originale, déterministe
x(t)=V · E(t) · M(t) · Σ Aᵢ sin(2πf₀rᵢt+θᵢ)/Σ Aᵢ.

- f₀ : fréquence de base, rᵢ : rapport, Aᵢ : amplitude non négative, θᵢ : phase (degrés dans le formulaire).
- E(t) : attaque et relâchement linéaires, éventuellement multipliés par exp(−λt). λ est en s⁻¹.
- M(t)=1−d/2(1−cos(2πfₘt)) : trémolo (d 0–1, fₘ en Hz).
- V : plafond d'amplitude 0–0,8. La normalisation par la somme des amplitudes empêche l'écrêtage du moteur, sans prétendre égaliser le volume perçu. Si toutes les amplitudes sont nulles, silence.
- Échantillonnage 8–48 kHz ; création Android 48 kHz, mono, durée 0,2–10 s, 1–16 composantes. Les fréquences centrales (et la bande du trémolo) doivent rester sous Nyquist. Une enveloppe finie n'est pas parfaitement limitée en bande.
- Presets : harmoniques 1,2,3… ; rapports pythagoriciens (1,9/8,81/64,4/3,3/2,27/16,243/128,2) ; puissances de φ ; Fibonacci 1,2,3,5,8… ; premiers 1 (fondamentale),2,3,5,7… ; rapports libres. Ces familles sont des hypothèses déterministes, pas des preuves que le résultat est agréable. Le nombre premier 1 n'est pas premier : il désigne uniquement la fondamentale du preset.
- Le preset « bol mathématique amorti » est une hypothèse de timbre, pas une simulation physique calibrée.

## Export et validation
WAV RIFF PCM16 mono. Le gain de sécurité de l'export vaut 1 sauf dépassement de pleine échelle (0,95/crête). L'audition des fenêtres est une répétition normalisée à 40 % et fondue aux extrémités, distincte du WAV brut. Le canal entier conserve sa durée.
Le moteur n'utilise ni LLM, ni réseau, ni modèle entraîné. Les WAV de référence préexistants sont inchangés.

## Interprétation et pistes futures
Comparer les sons avec les mesures existantes et le protocole A/B, plutôt que déduire une préférence du seul composite. Pistes : modulation de fréquence, ADSR avec sustain, filtrage et réponse impulsionnelle, modèle modal physique de bol, spectrogramme interactif temps-fréquence, génération de séquences via Markov. Ces pistes ne sont pas incluses en 0.8.0.
