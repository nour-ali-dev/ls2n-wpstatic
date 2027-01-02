# WPStatic requirements

## Command-line tool for v1

| Feature | Acceptance criteria |
| --- | --- |
| Read the configuration | Read the source URL, public domain and output directory for each site. |
| Validate an entry | Report missing fields, invalid URLs and inaccessible destinations. |
| Export one site | Run Wget from Java. Serve the static copy locally and verify navigation, images and styles. |
| Process multiple sites | If the second site fails, keep its previous copy, report the cause and continue with the third site. |

## Full application

These requirements describe proposed features beyond the command-line tool. The team still needs to agree on the integration details.

| ID | Feature | Expected behavior |
| --- | --- | --- |
| FR-01 | Authentication | Users with active accounts can sign in. Users with disabled accounts cannot start a new session. |
| FR-02 | Accounts | An administrator creates an account. The recipient sets a password through a single-use activation link that expires. |
| FR-03 | Site configuration | An administrator sets the source URL, public URL and destination. The tool rejects destinations already assigned to another site. |
| FR-04 | Site assignments | Editors can manage publication for multiple assigned sites. The backend rejects direct requests for sites outside their assignments. |
| FR-05 | Scheduling | An administrator sets the schedule. Each time the schedule runs, it triggers a request for every active site on that schedule. |
| FR-06 | Manual export | An authorized editor or administrator receives a tracking ID for an active site, even if it has no schedule. No additional approval is required. |
| FR-07 | Scheduled export | Automatic and manual requests share a queue. Repeated requests for a site reuse its pending job. |
| FR-08 | Change detection | A standalone check reports whether the source has changed without publishing or updating the baseline. The first export must publish the site. |
| FR-09 | Static site generation | The engine fetches pages and assets, rewrites internal links for the public domain and reports any dynamic features it detects that the static copy cannot preserve. |
| FR-10 | Publication | The validated copy goes live. If an error occurs before the switch, the previous copy remains available. |
| FR-11 | Tracking | Authorized users can view the status, timestamps, processing steps and cause of any failure. |
| FR-12 | Notifications | The event and user permissions determine who receives a notification. Each recipient has an independent read status. |
| FR-13 | Retry | An administrator can retry a failed export and trace the retry back to the original failure. |

## Non-functional requirements

- **NFR-01 — Isolation.** Two exports of the same site must never publish simultaneously. Each site’s files stay within its assigned destination.
- **NFR-02 — Workload.** Start with one worker for the entire application. Measure processing times before increasing concurrency.
- **NFR-03 — Availability.** Simulate both a download failure and a deployment failure. Verify that the previous copy and the stored hashes remain intact.
- **NFR-04 — Traceability.** When requests share a job, retain the original trigger and the identity of each distinct requester.

## End-to-end acceptance scenario

A schedule creates an export job for site A. Before the job starts, two editors assigned to A request immediate publication. A third editor, assigned only to B, tries to do the same for A.

The queue must contain one job for A with two requesters. The backend must reject the third request. The job must perform a full export even if the hashes match. The original trigger remains `SCHEDULED`.
