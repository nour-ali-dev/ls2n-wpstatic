# Exigences de WPStatic

## Première étape en console

| Fonction | Critère de vérification |
| --- | --- |
| Lire la configuration | Pour chaque site, lire l’URL source, le domaine public et le répertoire de sortie. |
| Valider une entrée | Signaler les champs manquants, une URL incorrecte ou une destination inaccessible. |
| Exporter un site | Lancer Wget depuis Java, puis ouvrir la copie sur un serveur local et vérifier la navigation, les images et les styles. |
| Traiter plusieurs sites | Si le deuxième site échoue, conserver sa copie précédente, signaler la cause et poursuivre avec le troisième. |

## Application complète

Les critères ci-dessous décrivent les fonctionnalités envisagées au-delà de l’outil en console. Les détails d’intégration restent à valider en équipe.

| Référence | Fonction | Résultat observable |
| --- | --- | --- |
| RF-01 | Authentification | Un utilisateur actif peut se connecter. Une personne désactivée ne peut plus ouvrir de session. |
| RF-02 | Comptes | L’administrateur crée un compte. Le destinataire choisit son mot de passe via un lien d’activation temporaire et à usage unique. |
| RF-03 | Configuration | L’administrateur définit les URL source et publique ainsi que la destination. L’outil refuse une destination déjà attribuée. |
| RF-04 | Affectations | Un éditeur peut gérer les publications de plusieurs sites attribués. Une demande directe pour un autre site est refusée par le backend. |
| RF-05 | Planification | L’administrateur configure les échéances. Une échéance déclenche une demande pour chaque site actif concerné. |
| RF-06 | Export manuel | Un éditeur autorisé ou un administrateur obtient un identifiant de suivi pour un site actif, même sans planification. Aucune validation humaine supplémentaire n’est nécessaire. |
| RF-07 | Export planifié | Une demande automatique partage la même file que les demandes manuelles. Les demandes répétées réutilisent le travail en attente pour le site. |
| RF-08 | Détection | Une vérification seule indique si la source a changé sans publier ni modifier la référence. Le premier export doit publier. |
| RF-09 | Génération | Les pages et ressources sont récupérées, les liens internes sont adaptés au domaine public et les fonctions dynamiques perdues sont signalées quand elles sont détectées. |
| RF-10 | Publication | La copie validée devient publique. En cas d’échec avant la bascule, la copie déjà publiée reste accessible. |
| RF-11 | Suivi | Les personnes autorisées peuvent consulter le statut, les dates, les étapes et la cause d’un échec. |
| RF-12 | Notifications | Les destinataires dépendent de l’événement et des droits. Chaque personne dispose de son propre état de lecture. |
| RF-13 | Relance | L’administrateur peut relancer un export échoué et retrouver la trace de l’échec initial. |

## Contraintes transversales

- **RNF-01 — Isolation.** Deux exports du même site ne doivent jamais publier simultanément. Les fichiers d’un site restent dans sa destination.
- **RNF-02 — Charge.** Démarrer avec un seul worker pour toute l’application. Mesurer les temps avant d’augmenter le parallélisme.
- **RNF-03 — Continuité.** Simuler une erreur de téléchargement et une erreur de déploiement. Vérifier que la copie précédente et les empreintes enregistrées restent intactes.
- **RNF-04 — Traçabilité.** Les demandes regroupées conservent le premier déclencheur et l’identité de chaque demandeur distinct.

## Scénario commun de vérification

Une échéance crée un export pour le site A. Avant son démarrage, deux éditeurs affectés à A demandent une publication immédiate. Un troisième éditeur, affecté uniquement à B, tente la même opération sur A.

La file doit contenir un seul travail pour A avec deux demandeurs. Le backend refuse la troisième demande. L’export doit être complet, même si les empreintes sont identiques. Le déclencheur initial reste `SCHEDULED`.
