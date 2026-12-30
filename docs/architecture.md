# Architecture proposée

## Export en ligne de commande

Le programme Java lit la configuration de chaque site dans un fichier CSV. Il lance Wget pour récupérer les pages et les ressources dans un répertoire temporaire, puis vérifie la copie obtenue. Il ne remplace la copie précédente qu’après validation.

Si un site échoue, le programme indique le site et le motif de l’échec, puis passe au suivant. Ce parcours doit pouvoir fonctionner sur un poste de développement sans base de données.

## Intégration envisagée

| Composant | Responsabilité |
| --- | --- |
| Gestion des sites | Vérifier les droits, conserver les paramètres de publication et identifier les éditeurs concernés. |
| Orchestration | Déclencher les exports manuels et planifiés, suivre leur état et conserver les résultats. |
| Moteur d’export | Récupérer les ressources, adapter les liens, valider la copie et signaler le résultat de la publication. |

Une demande acceptée peut attendre dans la file. Le suivi doit donc distinguer l’acceptation de la demande et la publication effective du site.

Voir les [échanges proposés](contracts/README.md) et les [scénarios de séquence](diagrams/README.md).
