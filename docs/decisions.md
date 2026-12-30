# Choix de conception et questions ouvertes

## Publication à la demande et publication planifiée

Erwan privilégie les deux modes. Un éditeur peut publier une modification urgente sur un site dont il a la charge. La planification assure les mises à jour régulières sans intervention de l’éditeur.

## Choix proposés pour l’intégration

| Sujet | Proposition | Objectif |
| --- | --- | --- |
| Accès | Associer les éditeurs aux sites dans `SiteEditor` et vérifier chaque demande côté backend. | Permettre à plusieurs éditeurs de gérer le même site. |
| Charge | Commencer avec un seul processus de traitement pour la file et regrouper les demandes en attente par site. | Éviter les exports simultanés du même site. |
| Planification | Autoriser plusieurs sites à partager une règle et conserver la prochaine échéance. | Modifier une fréquence commune en une opération. |
| Changements | Comparer les empreintes des ressources sources à celles de la dernière publication réussie. | Éviter une publication planifiée inutile après une vérification complète. |
| Reprise | Préparer la copie à part et conserver la version en ligne jusqu’à la vérification de la nouvelle. | Rétablir la copie précédente en cas d’échec de la mise en ligne. |

Une expression cron à cinq champs indique la minute, l’heure, le jour du mois, le mois et le jour de la semaine. Par exemple, `0 2 * * 1,3,5` prévoit une demande à 2 h le lundi, le mercredi et le vendredi. L’heure de traitement dépend de la file.

## Questions à trancher ensemble

- Quel fuseau horaire utiliser pour les planifications ?
- Comment vérifier la publication si le moteur s’arrête avant de transmettre le résultat ?
- Quels fichiers conserver après un export et pendant combien de temps ? Les tickets [#11](https://github.com/nour-ali-dev/ls2n-wpstatic/issues/11) et [#28](https://github.com/nour-ali-dev/ls2n-wpstatic/issues/28) abordent le stockage et les captures d’écran.
- Faut-il pouvoir restaurer une version plus ancienne après une publication réussie ?

[Modèle de données proposé](database/README.md) · [Critères de vérification](exigences.md)
