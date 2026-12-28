# WPStatic — Consignes de développement

Lire le README à la racine, puis les exigences et les décisions liées à la tâche. Consulter les fichiers suivants selon le sujet.

- Périmètre et critères de test — `docs/exigences.md` et `docs/decisions.md`
- Responsabilités — `docs/architecture.md` et `docs/repartition-des-taches.md`
- Interfaces — `docs/contracts/README.md`
- Données — `docs/database/README.md` et `docs/database/schema.dbml`
- Scénarios — `docs/diagrams/README.md`

## Travail en équipe

- Écrire les identifiants du code en anglais et la documentation du projet en français.
- Limiter chaque modification à la tâche confiée. Respecter les travaux des autres membres.
- Distinguer une proposition, un choix validé et une fonctionnalité déjà implémentée. Pour vérifier ce qui existe, consulter le code et les tests.
- Si une ambiguïté change le comportement demandé ou une interface partagée, présenter les options à l’équipe avant de trancher.
- Garder le frontend, les captures d’écran et la restauration historique hors du travail courant sauf demande explicite.

## Vérification

- Associer les tests aux critères de la tâche. Couvrir les erreurs pertinentes et les accès refusés.
- Utiliser des données fictives, un répertoire temporaire et un serveur de test. Ne pas publier sur le serveur du LS2N pendant les tests.
- Identifier les commandes disponibles dans le dépôt. Exécuter les vérifications pertinentes et indiquer les résultats, y compris les tests impossibles à lancer.
- Actualiser les documents concernés si le comportement convenu évolue. Ne jamais ajouter de secrets au dépôt.
