# Proposed data model

[DBML source](schema.dbml) · [Full-size diagram](schema.svg) · [Design decisions](../decisions.md)

![Relationships between the 11 WPStatic tables](schema.svg)

## Reading the model

The diagram uses `PK` for a primary key, `FK` for a foreign key, `U` for a unique value and `?` for an optional value. The DBML source lists composite constraints. The model currently targets MySQL. Once the team confirms the technology stack, the next step is to write database migrations.

| Tables | Purpose |
| --- | --- |
| `User`, `UserToken` | Accounts, account status and activation |
| `Site`, `SiteEditor` | Publication settings and editor assignments |
| `Schedule` | Shared recurrence rule and next run time |
| `Export`, `ExportRequester`, `ExportLog` | Export jobs, distinct requesters and event logs |
| `SiteResource` | Latest published hashes, unique per site and URL |
| `Notification`, `NotificationRecipient` | Shared message and per-recipient status |

## Rules to test beyond the schema

| Original trigger | triggeredBy | scheduleId | retryOfId | Initial forceFullExport |
| --- | --- | --- | --- | --- |
| MANUAL | Authorized user | NULL | NULL | true |
| SCHEDULED | NULL | Schedule ID | NULL | false |
| RETRY | Administrator | NULL | Failed export ID for the same site | true |

A manual request or retry can force a pending scheduled job to perform a full export. Record the requester and the mode change in the same transaction. Keep each requester’s earliest request time.

A site can have at most one `PENDING` job and one `RUNNING` job. A global unique constraint on site and status would also prevent the system from keeping multiple past successes. Test concurrent requests and job claiming in the chosen database.

A job moves from `PENDING` to `RUNNING`, then to `SUCCEEDED`, `FAILED` or `SKIPPED`. Record timestamps, the reason for skipping a job and a summary of any error. A standalone change check must never update `SiteResource`.
