# Design decisions and open questions

## On-demand and scheduled publication

Erwan favors supporting both modes. Editors can publish urgent changes to their assigned sites. Scheduled exports keep public copies up to date without requiring editors to intervene.

## Proposed integration decisions

| Topic | Proposal | Purpose |
| --- | --- | --- |
| Access | Assign editors to sites through `SiteEditor` and check every request in the backend. | Allow multiple editors to manage the same site. |
| Workload | Start with one queue worker and combine pending requests for each site. | Prevent simultaneous exports of the same site. |
| Scheduling | Allow sites to share a schedule and store its next run time. | Change the frequency for several sites in one operation. |
| Change detection | Compare source resource hashes with those from the last successful publication. | Skip unnecessary scheduled publications after a complete check. |
| Recovery | Prepare the new copy separately and keep the live version available until the new copy passes validation. | Restore the previous copy if deployment fails. |

A five-field cron expression specifies the minute, hour, day of the month, month and day of the week, in that order. For example, `0 2 * * 1,3,5` requests an export at 02:00 every Monday, Wednesday and Friday. The queue determines when processing starts.

## Questions for the team

- Which time zone should schedules use?
- How can we verify what went live if the engine stops before reporting the result?
- Which files should we retain after an export, and for how long? Issues [#11](https://github.com/nour-ali-dev/ls2n-wpstatic/issues/11) and [#28](https://github.com/nour-ali-dev/ls2n-wpstatic/issues/28) cover storage and screenshots.
- Should users be able to restore an older version after a successful publication?

[Proposed data model](database/README.md) · [Acceptance criteria](requirements.md)
