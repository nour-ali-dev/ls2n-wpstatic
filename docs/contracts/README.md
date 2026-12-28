# Interfaces proposées

Document de discussion. Les noms, types, codes d’erreur et mécanismes de transport restent à convenir avant de figer les contrats.

| Appel | Données transmises | Résultat attendu |
| --- | --- | --- |
| Orchestration vers gestion | Identité authentifiée et identifiant du site | Autorisation ou refus, configuration du site actif si autorisé |
| Gestion vers orchestration | Identifiant de planification | Existence et état de la règle |
| Orchestration vers gestion | Identifiant de planification | Sites actifs associés |
| Worker vers moteur | Mode, identifiant du site, URL source, URL publique, destination, référence des ressources, indicateur de génération forcée | Résultat, avertissements, étapes et nouvelles empreintes en cas de publication réussie |
| Orchestration vers notifications | Site, export, déclencheur initial, demandeurs et événement | Notifications selon les rôles et canaux |

## Points à convenir

- Comparer l’appel d’une bibliothèque et l’exécution d’un outil en ligne de commande avec des échanges JSON. Le moteur doit être testable indépendamment de MySQL.
- Distinguer une vérification seule, qui rapporte les changements, d’un export qui peut aboutir à `SUCCEEDED`, `FAILED` ou `SKIPPED`.
- Définir le traitement des délais dépassés, des sorties invalides, des erreurs partielles et des pertes de contact après publication.
- Prévoir des exemples d’entrée et de sortie communs aux tests du backend et du moteur une fois le format validé.
