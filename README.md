# WPStatic — Static exports for LS2N WordPress sites

Editors update their sites on LS2N’s internal WordPress installation. WPStatic will create static copies that visitors can browse on a public web server. If an export fails, the last published copy must remain available.

## First milestone

The [v1 milestone](https://github.com/nour-ali-dev/ls2n-wpstatic/milestone/1) focuses on command-line exports. For each site listed in a CSV file, the Java program must validate the configuration, run Wget and report the result. If one site fails, the program must continue with the remaining sites.

The [project issues](https://github.com/nour-ali-dev/ls2n-wpstatic/issues) track planned features and progress.

## Documentation

- [Requirements and acceptance criteria](docs/requirements.md)
- [Sequence diagrams](docs/diagrams/README.md)
- [Proposed architecture](docs/architecture.md)
- [Backend and export engine interface](docs/contracts/README.md)
- [Data model and DBML source](docs/database/README.md)
- [Design decisions and open questions](docs/decisions.md)
- [Meeting notes](docs/meetings/README.md)
