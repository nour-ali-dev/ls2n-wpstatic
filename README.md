# WPStatic — Export statique des sites WordPress du LS2N

Les éditeurs mettent à jour leurs sites dans le WordPress interne du LS2N. WPStatic doit produire une copie statique que les visiteurs peuvent consulter sur un serveur public. Si un export échoue, la dernière copie publiée doit rester accessible.

## Première étape

Le [jalon v1](https://github.com/nour-ali-dev/ls2n-wpstatic/milestone/1) vise un export en ligne de commande. Pour chaque site indiqué dans un fichier CSV, le programme Java doit vérifier la configuration, lancer Wget et signaler le résultat. Une erreur sur un site ne doit pas bloquer les suivants.

Les [tickets du projet](https://github.com/nour-ali-dev/ls2n-wpstatic/issues) indiquent les fonctionnalités prévues et leur avancement.

## Documentation

- [Exigences et critères de vérification](docs/exigences.md)
- [Diagrammes de séquence](docs/diagrams/README.md)
- [Architecture proposée](docs/architecture.md)
- [Échanges entre le backend et le moteur](docs/contracts/README.md)
- [Modèle de données et source DBML](docs/database/README.md)
- [Choix de conception et questions ouvertes](docs/decisions.md)
- [Comptes rendus des réunions](docs/reunions/README.md)
