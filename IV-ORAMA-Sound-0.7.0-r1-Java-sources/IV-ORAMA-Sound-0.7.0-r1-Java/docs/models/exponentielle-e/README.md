# Exponentielle et e — V0.2.0

**But.** Décrire et estimer la décroissance théorique d'une amplitude au cours du temps, notamment après une excitation isolée.

**Mathématiques.** A(t)=A₀ exp(-λt), où A₀ est l'amplitude initiale non négative, t ≥ 0 en secondes et λ ≥ 0 en s⁻¹. Lorsque λ=0, l'amplitude reste constante. Pour deux amplitudes strictement positives observées à Δt > 0, la décroissance estimée est λ=(ln(A₁)−ln(A₂))/Δt. Une amplitude croissante est rejetée par cet estimateur.

**Code.** ExponentialEnvelope, module acoustics. L'amplitude initiale, le coefficient temporel et le temps doivent être finis. Le calcul est analytique ; aucune valeur n'est encodée en flux sonore. L'estimation ne dépend pas d'un seuil de silence arbitraire.

**Validation.** À t=0 l'amplitude vaut A₀ ; A₀=1 et λ=2 donnent 1/e à t=0,5 s ; la décroissance inverse connue retrouve λ=2. Cas λ=0, temps NaN, coefficient négatif et estimation d'une croissance réussis.

**Limites.** Un ajustement local est désormais disponible : régression du logarithme du RMS sur des blocs contigus après le maximum. Le résultat est accepté uniquement si la pente est négative, la baisse est ≥10 dB, R² ≥0,85 et six blocs complets ou plus sont utilisés (paramètres configurables). Un bol physique peut avoir plusieurs exponentielles, des battements et des bruits parasites. Un estimateur à deux points est sensible au bruit et ne suffit pas pour conclure à une loi de décroissance réelle.

**Référence.** Solution de l'équation différentielle dA/dt = −λA ; logarithme naturel.

**Résultat V0.2.0.** Bol frappé : λ=0,4183 s⁻¹, R²=0,9715 de 0,7 à 11,3 s ; bol continu : R²=0,6014 (rejet). La régression est descriptive, sur des sons artificiels ; elle ne prouve pas une décroissance exponentielle physique. Un tableau numérique de décroissance connue et un cas constant ont également été vérifiés.
