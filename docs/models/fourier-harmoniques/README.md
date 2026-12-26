# Fourier, harmoniques et analyse spectrale — V0.2.0

**But.** Décrire une série harmonique théorique et caractériser la puissance fréquentielle d'un enregistrement existant.

**Mathématiques.** Le partiel n est décrit par f_n = n f₀ et amplitude relative n^(-α). La FFT calcule la DFT non normalisée X[k] = somme x[j] exp(-2πi jk/N). Une fenêtre de Hann périodique précède la FFT ; les puissances unilatérales sont normalisées par N × somme(w²), doublées pour les bins hors DC et Nyquist, puis moyennées sur canaux et fenêtres complètes. La largeur de bin vaut fs/N.

**Code.** HarmonicSeriesModel (acoustics), Radix2Fft et SpectralAnalyzer (spectral). Paramètres : α ≥ 0, 1–4096 partiels, fréquences sous Nyquist. FFT : taille puissance de deux 64–65536 pour l'analyse ; config proposée N=16384 et pas=8192, 48 kHz issu de l'entrée donne 2,9296875 Hz/bin. Aucun partiel au-dessus de Nyquist n'est silencieusement omis.

**Validation.** Amplitudes théoriques, rejet Nyquist, FFT d'une impulsion numérique, DFT directe complexe, silence et deux WAV passent. NumPy indépendant retrouve tous les cinq pics de chaque WAV et les puissances (logs fournis).

**Limites.** Le pic dominant n'est pas nécessairement la fondamentale ; deux maxima peuvent appartenir à un même mode. Interpolation sub-bin facultative sur les trois log-puissances voisines, avec décalage borné à ±0,5 bin ; les maxima proches sont filtrés (cinq bins par défaut) et les seuils sont configurables. Pas de séparation physique des modes, de fondamentale musicale ni de correction de fuite spectrale DC. Le spectre moyenné masque une évolution dans le temps.

**Référence.** DFT et FFT radix-2 de Cooley–Tukey ; fenêtre de Hann ; moyennage de spectres de type Welch.

**Validation V0.2.0.** Trois tailles FFT (8192, 16384, 32768) reproduisent des estimations dominantes proches pour chaque WAV. NumPy retrouve les bins retenus, les centres interpolés et les fractions locales de puissance. L’écart inter-résolutions n’est pas une précision absolue.
