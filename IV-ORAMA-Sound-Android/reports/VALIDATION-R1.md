# IV-ORAMA Sound 0.7.0-r1 — distribution Android

Révision de portabilité et de conditionnement de la version 0.7.0. Aucun nouveau modèle mathématique. Les deux éditions contiennent exactement les mêmes 64 fichiers Java des dix modules (sources et tests), vérifiés SHA-256 ; voir MOTEUR-SHA256-R1.txt.

## Contrôles réels
- Compilation séparée des dix modules, cible bytecode Java 17, JDK 21.0.13.1. Le fichier ct.sym est absent : les API Java 17 exactes ne sont pas certifiées.
- 178 tests moteur + 21 tests laboratoire : **199/199** dans chacune des éditions.
- CLI Java : référence bol frappé, export identique octet par octet au JSON 0.7.0. Une deuxième écriture au même chemin est rejetée avec FileAlreadyExistsException ; fichier initial inchangé.
- CLI du moteur livré dans Android : référence bol continu, export identique octet par octet au JSON 0.7.0.
- Android : analyse syntaxique de deux classes UI réussie, **pas** de résolution des symboles SDK, de build APK, de lint ou de test sur téléphone.

## Limites
Maven, Gradle et SDK Android absents dans l'environnement de contrôle. Les commandes Maven/Gradle et les scripts Windows n'ont pas été exécutés ici. Pas de wrapper Gradle fourni ; utiliser Gradle 8.9 installé ou le générer sur un poste équipé. Pas d'APK livré. Java pur = moteur et CLI, sans GUI de bureau. Android = interface native de laboratoire d'écoute et d'évaluation existante. Pas de synthèse musicale ajoutée.

Les rapports de validation antérieurs sont conservés comme historique.
