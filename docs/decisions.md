# Décisions de conception

Ce relevé synthétise les 27 choix de la conception proposée. La numérotation reprend les notes de travail. La préférence exprimée par Erwan concerne la complémentarité des exports manuels et planifiés. Les autres choix restent à valider en équipe avant de les considérer comme définitifs.

## Comptes et sites

| N° | Choix proposé | Raisonnement |
| --- | --- | --- |
| 1 | Affectations dans `SiteEditor` | Un éditeur peut suivre plusieurs sites et chaque site peut avoir plusieurs éditeurs. |
| 2 | Drapeau `User.isAdmin` et affectations par site | Un rôle unique rend difficile le cumul des deux fonctions. |
| 3 | Export manuel de tout site actif par un administrateur | Permettre une intervention sans affectation préalable. |
| 4 | Connexion locale par courriel et mot de passe | Éviter une dépendance initiale à un système institutionnel. |
| 5 | Création par un administrateur, activation par invitation | L’éditeur choisit son mot de passe sans le partager. |
| 6 | Jetons temporaires à usage unique, stockés sous forme d’empreintes | Limiter la réutilisation des liens. La récupération de mot de passe reste à confirmer. |
| 7 | Serveur public commun, répertoire distinct par site | Mutualiser le déploiement tout en isolant les destinations. |
| 8 | Conserver l’auteur et la date de chaque affectation | Permettre de vérifier qui a accordé un accès. |

## Planification

| N° | Choix proposé | Raisonnement |
| --- | --- | --- |
| 9 | Partager une planification entre plusieurs sites | Modifier une règle commune en une opération. |
| 10 | Rendre `Site.scheduleId` facultatif | Un site suit au plus une règle et peut fonctionner uniquement à la demande. |
| 11 | Générer une expression cron à partir des paramètres saisis | Permettre la configuration sans connaissance de la syntaxe. |
| 12 | Conserver `nextRunAt` pour chaque règle active | Repérer les échéances et afficher la prochaine exécution. |
| 13 | Après une interruption, rattraper une seule échéance par site actif concerné | Répéter toutes les échéances manquées récupérerait plusieurs fois le contenu actuel. |

**Lecture de cron.** Les cinq champs correspondent à la minute, l’heure, le jour du mois, le mois et le jour de la semaine. Par exemple, `0 2 * * 1,3,5` programme une demande à 2 h le lundi, le mercredi et le vendredi. L’heure de début du traitement dépend de la file. Le fuseau et la gestion du changement d’heure restent à fixer.

Réserver une échéance, créer ou réutiliser les travaux concernés et avancer la prochaine échéance dans une seule transaction afin d’éviter les doublons.

## Traitement et suivi

| N° | Choix proposé | Raisonnement |
| --- | --- | --- |
| 14 | Regrouper les demandes en attente par site | Pendant un export, accepter au plus un travail supplémentaire en attente pour ce site. |
| 15 | Nombre de workers configurable, **un seul par défaut pour toute l’application** | Limiter la charge initiale et autoriser plus tard le traitement parallèle de sites différents. |
| 16 | File FIFO commune, par date de création puis identifiant | Sélectionner le travail admissible le plus ancien. Une demande manuelle ne passe pas devant les autres. |
| 17 | Relance manuelle par l’administrateur après échec | Préserver le diagnostic initial et éviter les boucles de relance. Créer un travail lié à l’échec si aucun travail n’attend déjà. |
| 18 | Journaliser les étapes importantes, avertissements et erreurs | Faciliter le diagnostic sans produire une ligne par fichier téléchargé. |
| 19 | Notifications consultables et courriels ciblés | Réserver les courriels aux événements qui demandent une intervention. |
| 20 | Choisir les destinataires selon le rôle et l’événement | Prévenir les personnes capables d’agir, une seule fois par canal. |
| 21 | Séparer le message et ses destinataires | Chaque personne peut lire le message indépendamment des autres. |

| Événement | Administrateurs | Éditeurs concernés |
| --- | --- | --- |
| Succès manuel | Application | Demandeurs dans l’application |
| Succès planifié | Application | Tous les éditeurs affectés dans l’application |
| Échec | Application et courriel | Tous les éditeurs affectés dans l’application |
| Fonction dynamique perdue | Application | Tous les éditeurs affectés dans l’application et par courriel |

La politique pour les relances réussies et les travaux sans changement reste à préciser.

## Publication et reprise

**22 — Préserver la version en ligne.** Préparer et valider la copie dans un répertoire temporaire, puis basculer en une seule opération si le serveur le permet. En cas d’échec avant la bascule, conserver la copie précédente. Pour une première publication, le site reste alors inédit. L’historique des opérations est conservé. La restauration d’une ancienne copie après une publication réussie est proposée pour une version ultérieure.

**23 — Reporter les captures d’écran.** Réduire les traitements et le stockage de la V1. Confirmer le report avec l’équipe, car certains diagrammes de cas d’utilisation les prévoient.

**24 — Détecter les changements sans extension WordPress.** Comparer les URL et les empreintes SHA-256 des ressources sources avant transformation avec celles de la dernière publication réussie. La comparaison nécessite encore le téléchargement mais peut éviter la génération et le transfert.

- Publier intégralement lors du premier export, d’une demande manuelle ou d’une relance.
- Réserver `SKIPPED` aux exports planifiés non forcés dont la vérification complète confirme l’absence de changement. Une URL manquante après une erreur réseau ne prouve pas une suppression.
- En cas d’incertitude, tenter une génération complète. Si le contenu nécessaire reste indisponible, signaler un échec.
- Une vérification seule ne publie rien. Seul un succès de publication remplace les empreintes. Définir comment invalider la référence lorsque la destination ou les règles de réécriture changent.
- Si une demande manuelle rejoint un travail planifié en attente, activer `forceFullExport` sans modifier le déclencheur initial ni la position dans la file.

**25 — Surveiller les travaux longs.** Mesurer depuis `startedAt`. Un dépassement de délai déclenche une vérification. Vérifier l’arrêt du processus et l’état de publication avant de libérer le site. Fixer le seuil après des mesures et prévoir le cas où l’unique worker s’arrête.

**26 — Conserver l’historique.** Aucune purge automatique prévue au départ. Mesurer la croissance des journaux et confirmer la durée de conservation avec le LS2N.

**27 — Conserver les demandeurs distincts.** Pour chaque travail, enregistrer une seule fois chaque demandeur humain et sa première date de demande. Les nouvelles demandes ne remplacent pas le déclencheur initial. Une échéance sans intervention humaine peut ne compter aucun demandeur.
