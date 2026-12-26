# Nombres premiers, rapports et zêta réelle — V0.3.0

**But.** Examiner des rapports arithmétiques sans faire dépendre la primalité d'une fréquence arrondie en Hz. Le calcul de zêta sert uniquement de référence mathématique indépendante.

**Fondements.** PrimeModel fournit un crible d'Ératosthène borné, un test de primalité entier et des rapports p/q de premiers distincts, 1 < p/q ≤ 2. Les termes p,q sont au plus égaux à 31 par défaut. Les rapports observés sont rapprochés de cet ensemble selon leur écart absolu en cents. RatioControlAnalyzer compare les moyennes à 999 témoins appariés tirés uniformément sur l'échelle logarithmique d'une octave.

**Zêta réelle.** ZetaRealModel calcule Σₙ₌₁ᴺ n^(−s) pour 1 < s ≤ 64, N ≤ 1 000 000, par somme compensée. Pour s>1, les bornes théoriques du reste sont (N+1)^(1−s)/(s−1) et N^(1−s)/(s−1), issues de l'encadrement intégral. La précision flottante n'est pas formellement certifiée ; ces bornes ne constituent pas une preuve par arithmétique d'intervalles. Le rapport expose ζ(2) avec N=10 000, sans attribuer de score acoustique.

**Validation.** 1 229 premiers ≤ 10 000 ; ζ(2)=π²/6 et ζ(4)=π⁴/90 contenus dans les encadrements à tolérance numérique. Les deux WAV montrent des distances moyennes aux rapports premiers supérieures au témoin. Une vérification Python indépendante reproduit le crible de référence, les distances et le contrôle aléatoire.

**Limites.** Les 21 ratios premiers testés offrent davantage de possibilités de correspondance qu'une référence unique, d'où les témoins propres à chaque famille. Les résultats ne prouvent ni ne réfutent un rôle général des nombres premiers. Aucun lien acoustique de zêta n'est établi, ni prolongement analytique, ni étude des zéros.

**Référence.** Crible d'Ératosthène, série de Dirichlet réelle et critère intégral des séries positives.
