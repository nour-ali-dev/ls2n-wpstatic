# wpstatic (v1)

Export de sites web en versions statiques (HTML, CSS, JS, images).

## Contexte

Projet M2 ALMA. 

Objectif à terme : exporter automatiquement des sites WordPress internes en sites statiques, publiables sur un serveur web exposé.

- Recherche, formulaires et commentaires ne fonctionnent pas dans la version statique.


v1 : Backend simple en console, configuration par CSV  

## Prérequis

- Linux, macOS ou Windows avec **WSL**
- **JDK 21** ou plus récent
- `bash` et `wget`
- Une connexion Internet (dépendances Maven et sites à exporter)

Sous Ubuntu / WSL :

```bash
sudo apt update
sudo apt install -y openjdk-21-jdk wget
```

le projet fournit `./mvnw`.

## Installation

```bash
git clone https://github.com/nour-ali-dev/ls2n-wpstatic.git
cd ls2n-wpstatic-test/wpstatic
```

## Utilisation

Toutes les commandes se lancent depuis le dossier `wpstatic`.

Lancer les tests : 

```bash
./mvnw test
```

Exporter les sites de `sites.csv` :

```bash
WPSTATIC_CONSOLE_ENABLED=true ./mvnw spring-boot:run
```

Utiliser un autre fichier CSV :

```bash
WPSTATIC_CONSOLE_ENABLED=true ./mvnw spring-boot:run -Dspring-boot.run.arguments=autre.csv
```

Exporter un seul site, sans Java :

```bash
bash export.sh https://example.com/ export/test
```

Prévisualiser un export (nécessite `python3`) :

```bash
python3 -m http.server 8000 -d export/test
```

Puis ouvrir http://localhost:8000.

## Backend engine integration

Inject `fr.ls2n.wpstatic.engine.ExportEngine` and call `export(request)` once per
site and attempt. The caller owns authorization, destination locking and persistence.
Spring selects the only current adapter by default (`wpstatic.export.engine=legacy`).
The CSV runner is a separate, opt-in V1 entry point (`WPSTATIC_CONSOLE_ENABLED=true`).

Supply a unique UUID per attempt, a stable site UUID, an HTTP(S) source URI,
the public hostname and an authorized, dedicated destination path. The adapter
rejects URL user information and symlinks in the destination path. Keep secrets
out of query strings too, since V1 prints URLs to the console. Run V1 from
`wpstatic/` with Bash and GNU Wget. Use isolated test destinations only.
V1 replaces directories non-atomically and can accept incomplete downloads.
It always attempts a full export regardless of `forceFullExport` and
`previousResources`. It never returns `UNCHANGED`.

- `SUCCESS` with `UNVERIFIED` means the script reported success. Publication
  is unconfirmed. A script failure can also leave publication uncertain.
- A rejected request returns `FAILED` and `NOT_PUBLISHED` before script execution.
- V1 inherits console output. It returns no captured logs or resource hashes.
- Resource maps associate original absolute URLs with SHA-256 digests. Pass only
  a trusted baseline for this site. Preserve stored hashes when results lack a map.
  After an unverified outcome, treat the baseline as stale until reconciled.
  Replace it only on verified success with a complete manifest.

## Format du CSV

```csv
url,domaine,dossier
https://example.com/,exemple.com,export/test
https://books.toscrape.com/,books.toscrape.com,export/books
```

| Colonne | Description |
|---|---|
| `url` | Adresse du site. Ajouter le `/` final pour un sous-dossier. |
| `domaine` | Nom de domaine du site. |
| `dossier` | Dossier de sortie, un par site. |

## Fonctionnement

1. `CsvSiteReader` lit le CSV.
2. `SiteValidator` vérifie l'URL, le domaine et le dossier de chaque site.
3. `ExportService` lance `export.sh` pour chaque site.
4. `ConsoleRunner` affiche le résultat (succès, durée).

Comportement de l'export :

- Un site invalide est signalé et n'est pas exporté.
- Si deux sites ont le même dossier, seul le premier est exporté.
- Un site en échec ne bloque pas les suivants.
- En cas d'échec, l'ancien export est conservé.
- Un dossier non vide que le script n'a pas créé n'est jamais écrasé.
- `Success: true` peut inclure des pages en erreur (ex. 404) : lire la sortie de `wget`.
- `BUILD SUCCESS` ne garantit pas la réussite : vérifier `Success` pour chaque site.

## Arborescence

```
wpstatic/
├── pom.xml
├── mvnw, mvnw.cmd
├── export.sh                  # export d'un site avec wget
├── sites.csv                  # sites à exporter
├── sites_2.csv                # autre exemple de configuration
├── export/                    # résultats (non versionnés)
└── src/
    ├── main/
    │   ├── java/fr/ls2n/wpstatic/
    │   │   ├── WpstaticApplication.java   # démarrage
    │   │   ├── ConsoleRunner.java         # déroulement console
    │   │   ├── CsvSiteReader.java         # lecture du CSV
    │   │   ├── SiteValidator.java         # vérification d'un site
    │   │   ├── ExportService.java         # lancement du script
    │   │   ├── Site.java                  # url, domaine, dossier
    │   │   └── ResultatExport.java        # site, succès, durée
    │   └── resources/application.properties
    └── test/java/fr/ls2n/wpstatic/
```
## Docs

- Diagramme de classes : 

![Diagramme de classes](../out/docs/DiagrammeClasses_V1/DiagrammeClasses_V1.png)

- Diagramme cas d'utilisation : 

![Diagramme cas d'utilisation](../out/docs/CasUtilisation_V1/CasUtilisation_V1.png)

## Limites de la v1

- Les fichiers hébergés sur un autre domaine ne sont pas copiés.
- Certains liens peuvent encore pointer vers le site d'origine.
- Pas de planification, de base de données ni de gestion du nom de domaine.
- Le serveur web n'est pas encore configuré avec.
