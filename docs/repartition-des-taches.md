# Répartition proposée

Les trois membres choisissent ensemble les responsables. Chaque responsable développe et teste sa partie dans une branche dédiée à la tâche en cours.

| Module | Périmètre | Tables en écriture | Test indépendant |
| --- | --- | --- | --- |
| Gestion et authentification | Comptes, accès, sites, affectations, notifications et courriels | User, UserToken, Site, SiteEditor, Notification, NotificationRecipient | Simuler un résultat d’export et vérifier les destinataires. |
| Orchestration | Planifications, file, workers, suivi et relances | Schedule, Export, ExportRequester, ExportLog, SiteResource | Simuler les autorisations et le moteur, puis vérifier les demandes concurrentes et les états. |
| Moteur d’export | Récupération, comparaison, transformation, validation et publication | Aucune | Exporter un petit site de test vers un répertoire temporaire et provoquer un échec. |

La gestion associe le site à une planification existante. L’orchestration valide la référence et fournit la liste des planifications. Le moteur calcule les empreintes, l’orchestration les enregistre.

Avant le développement parallèle, convenir du schéma initial, des interfaces et du responsable des fichiers communs. Intégrer régulièrement des changements courts et tester rapidement un premier export de bout en bout.
