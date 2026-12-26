# Analyse spectrale temporelle STFT — V0.5.0

**But.** Compléter le spectre moyen de Fourier par une description de son évolution sur des fenêtres successives d'un fichier PCM existant.

**Mathématiques.** Fourier de courte durée sur Hann périodique, 8192 points et pas 4096 par défaut. Puissances unilatérales normalisées par l'énergie de la fenêtre, moyennées sur les canaux, bin DC exclu. Pour p(k) normalisé : centroïde Σ f(k)p(k), dispersion quadratique, entropie spectrale −Σ p ln p / ln(nombre de bins non DC). Flux = ½Σ |p_t(k)−p_(t−1)(k)|, entre 0 et 1. La fréquence dominante est le centre du bin maximum, pas la fondamentale ni un mode suivi.

**Paramètres.** Fenêtres entières seulement, fin incomplète déclarée ; actif si puissance non DC >0 et ≥ maximum des fenêtres × 10^(−40/10) (seuil configurable). Flux calculé uniquement si deux fenêtres adjacentes sont actives. Fenêtres silencieuses : métriques null. Budget maximal explicite.

**Validation.** Centroïde et dispersion d'une distribution numérique connue, silence, flux identique=0, distributions disjointes=1, fenêtres courtes et canaux désalignés. Python/NumPy recalcule chaque fenêtre et chaque flux sur les deux WAV.

**Limites.** Le spectre moyen par fenêtre n'est pas une identification des modes physiques, les fenêtres se recouvrent, les métriques sont sensibles au seuil d'activité et à la résolution de 5,859375 Hz/bin à 48 kHz. Un flux faible n'est pas automatiquement agréable. Aucun signal audio n'est modifié ou généré.

**Référence.** Transformée de Fourier de courte durée, fenêtre de Hann et distance de variation totale.
