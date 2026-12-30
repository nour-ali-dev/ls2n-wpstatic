# Proposed architecture

## Command-line export

The Java program reads each site’s configuration from a CSV file. It runs Wget to fetch pages and assets into a temporary directory, validates the resulting copy and replaces the previous copy only after validation succeeds.

If an export fails, the program identifies the site, reports the cause and continues with the next site. This workflow must run on a development machine without a database.

## Proposed integration

| Component | Responsibilities |
| --- | --- |
| Site management | Check permissions, store publication settings and identify the editors assigned to each site. |
| Orchestration | Trigger manual and scheduled exports, track their status and store results. |
| Export engine | Fetch assets, rewrite links, validate the static copy and report the publication outcome. |

An accepted request may wait in the queue. Status tracking must distinguish when the system accepts a request from when the site goes live.

See the [proposed interface](contracts/README.md) and [sequence diagrams](diagrams/README.md).
