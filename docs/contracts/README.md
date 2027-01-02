# Proposed interface between the backend and the export engine

## Standalone mode

The CSV file contains one row per site. The source URL, public domain and output directory are required. An optional site name makes the results easier to read.

```csv
siteName,sourceUrl,publicDomain,outputDirectory
Team A,https://intranet.example.org/team-a/,team-a.example.org,./exports/team-a
```

## Backend requests

One proposal is for the backend to run the command-line engine for one site at a time and exchange JSON files with it. The backend checks permissions and manages the database.

| Direction | File | Contents |
| --- | --- | --- |
| Input | `request.json` | Export and site IDs, publication settings, options and a flag to force a full export. |
| Input | `previous-resources.json` | Resource hashes from the last successful publication, keyed by source URL. |
| Output | `result.json` | Status, publication confirmation, timestamps, statistics and any error. |
| Output | `resources.json` | New hashes keyed by source URL. |
| Output | `warnings.json` | Warnings linked to the affected pages and assets. |
| Output | `events.json` | Processing steps and events for tracking the export. |

The engine writes diagnostic information to `execution.log`. The backend replaces the baseline hashes only after it receives confirmation that publication succeeded. A failed download alone does not establish that the source resource was deleted.

## Points to confirm

- Agree on field names, units and exit codes using one shared success example and one failure example.
- Map engine results to the [data model](../database/README.md). The proposed mappings are `SUCCESS → SUCCEEDED`, `UNCHANGED → SKIPPED` and `FAILED → FAILED`.
- Decide how to report a publication when the result file is missing or unreadable.
