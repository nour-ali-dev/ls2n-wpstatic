# Modèle de données proposé

[Source DBML](schema.dbml) · [Diagramme en pleine taille](schema.svg) · [Décisions](../decisions.md)

![Relations entre les 11 tables de WPStatic](schema.svg)

## Lecture du modèle

Les symboles PK, FK, U et ? désignent la clé primaire, une clé étrangère, une valeur unique et une valeur facultative. Les contraintes composites figurent dans la source DBML. Le modèle cible MySQL à ce stade. Il faudra le traduire en migrations après validation de la pile technique.

| Tables | Rôle |
| --- | --- |
| `User`, `UserToken` | Comptes, statut et activation |
| `Site`, `SiteEditor` | Paramètres de publication et affectations |
| `Schedule` | Règle de récurrence partagée et prochaine échéance |
| `Export`, `ExportRequester`, `ExportLog` | Travail, demandeurs distincts et journal |
| `SiteResource` | Dernières empreintes publiées, uniques par site et URL |
| `Notification`, `NotificationRecipient` | Message commun et état propre à chaque destinataire |

## Règles à tester en plus du schéma

| Déclencheur initial | triggeredBy | scheduleId | retryOfId | forceFullExport initial |
| --- | --- | --- | --- | --- |
| MANUAL | Utilisateur autorisé | NULL | NULL | true |
| SCHEDULED | NULL | Planification | NULL | false |
| RETRY | Administrateur | NULL | Export échoué du même site | true |

Une demande manuelle ou une relance peut forcer un travail planifié encore en attente. L’opération doit enregistrer le demandeur et le changement de mode ensemble. Conserver la première date de demande de chaque personne.

Un site peut avoir au plus un travail `PENDING` et un `RUNNING`. Une contrainte unique globale sur le couple site et statut empêcherait aussi de conserver plusieurs succès passés. Tester les demandes concurrentes et la prise en charge d’un travail dans la base choisie.

Un travail passe de `PENDING` à `RUNNING`, puis à `SUCCEEDED`, `FAILED` ou `SKIPPED`. Consigner les dates, le motif d’un saut et le résumé d’une erreur. Une vérification seule ne modifie jamais `SiteResource`.
