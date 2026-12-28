# Architecture proposée

Deux modules du backend partagent une base relationnelle. Un moteur autonome prépare et publie les fichiers. Le choix du langage, du framework et du mode d’appel du moteur reste ouvert.

## Déroulement d’un export

1. Pour une demande manuelle, le backend identifie l’utilisateur et vérifie ses droits sur le site. Pour une échéance, le planificateur sélectionne les sites actifs concernés.
2. L’orchestration crée ou réutilise un travail en attente. L’utilisateur peut consulter son identifiant sans attendre la publication.
3. Le worker réserve le premier travail admissible. Il récupère la configuration et les empreintes de la dernière publication.
4. Le moteur récupère les ressources. Selon le mode demandé, il vérifie les changements ou génère une copie complète. Il valide cette copie avant publication.
5. Le backend enregistre le résultat et les journaux. Il remplace les empreintes uniquement après confirmation de publication et transmet les événements au module de notifications.

Une panne entre la publication et la mise à jour de la base peut laisser deux états incohérents. Définir un contrôle de reprise avant de relancer automatiquement un processus dont l’issue est inconnue.

Voir les [interfaces proposées](contracts/README.md) et la [répartition du travail](repartition-des-taches.md).
