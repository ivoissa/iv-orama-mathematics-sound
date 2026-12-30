# Entropie de Shannon — V0.4.0

**But.** Mesurer la diversité des niveaux acoustiques observés, indépendamment de la notion de beauté. L'entropie ne récompense ni l'ordre ni le hasard en soi.

**Mathématiques.** H(X)=−Σ pᵢ log₂(pᵢ), avec 0 log 0=0. ShannonEntropy travaille sur des effectifs non négatifs et fournit le nombre d'observations, les bits et H/log₂(K) pour K états possibles. Une distribution vide ne donne pas de score.

**Application.** InformationAnalyzer utilise les blocs RMS complets de V0.2.0. Les niveaux sont relatifs au maximum : quatre états délimités par −40, −20 et −6 dB (configurables, seuil égal classé dans l'état supérieur). Ce sont des classes d'amplitude, pas des notes. Le silence total est non analysable. Un bloc final incomplet est omis et déclaré.

**Validation.** Quatre classes équiprobables donnent 2 bits ; une seule classe donne 0 ; deux classes équiprobables donnent 1 bit. Les effectifs négatifs sont rejetés, le vide est non renseigné. Référence Python indépendante sur les WAV : frappé 1,71246 bits ; continu 1,22247 bits.

**Limites.** L'entropie marginale ne voit pas l'ordre des blocs. Trier ou mélanger les mêmes valeurs ne change pas l'histogramme. Les seuils de discrétisation et la durée du bloc influencent le résultat. Ce n'est pas une mesure de la complexité musicale universelle. Évaluation perceptive et sensibilité à la configuration restent nécessaires.

**Référence.** Claude Shannon, A Mathematical Theory of Communication, 1948.
