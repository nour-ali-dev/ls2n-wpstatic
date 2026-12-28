# WPStatic — Export statique des sites WordPress du LS2N

WPStatic doit publier une copie statique d’un site WordPress du réseau interne du LS2N sur un serveur web public. Les éditeurs continuent à modifier le contenu dans WordPress.

## Problématique

Comment publier les mises à jour sans exposer l’instance WordPress interne, sans interrompre le site public en cas d’échec et sans monopoliser les ressources partagées entre plusieurs sites ?

## Objectifs

- Permettre à un éditeur de demander la publication de ses modifications à tout moment.
- Maintenir les copies publiques à jour grâce aux exports planifiés par l’administrateur.
- Suivre chaque demande, expliquer les échecs et préserver le site déjà en ligne.

## Périmètre de travail

La première étape couvre le backend et le moteur d’export. La documentation distingue les besoins exprimés des choix techniques proposés à l’équipe. Le choix des technologies et le mode de communication avec le moteur restent à valider.

## Documentation

- [Exigences et critères d’acceptation](docs/exigences.md)
- [Diagrammes UML](docs/diagrams/README.md)
- [Architecture proposée](docs/architecture.md)
- [Modèle de données et source DBML](docs/database/README.md)
- [Choix techniques et décisions de conception](docs/decisions.md)
- [Interfaces entre les modules](docs/contracts/README.md)
- [Répartition du travail](docs/repartition-des-taches.md)
- [Étapes du projet](docs/roadmap.md)
- [Comptes rendus des réunions](docs/reunions/README.md)
