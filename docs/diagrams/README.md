# UML diagrams

[Back to the project overview](../../README.md)

## Adding or updating a diagram

Place the SVG file and its editable source in this directory.

Copy the template into the relevant section. Replace the bracketed text and filenames, then remove any sections that do not apply.

### Copyable template

```markdown
#### [Diagram title]

**Description**

[Describe the purpose of the diagram.]

**Preconditions**

[List the conditions that must hold before the scenario starts.]

**Expected results**

[Describe the outcomes for both success and failure.]

**Assumptions**

[State any assumptions and design decisions.]

![Diagram description](FILE-NAME.svg)

[Editable source](SOURCE-FILE-NAME)
```

## Use case diagrams

## Sequence diagrams

### High-level sequences

#### Site configuration and publication settings

**Goal** — Save the source URL, destination directory, public domain and assigned editor.

**Precondition** — The administrator is signed in.

**Outcome** — The tool saves the configuration or reports a validation or storage error.

**Assumption** — The administrator adds the site directly. The team still needs to confirm whether editors can request that a site be added.

![Site configuration and publication settings, including success and failure paths](site-configuration-high-level.svg)

#### Export schedule configuration

**Goal** — Set or change the timing and frequency of automatic exports.

**Preconditions** — The administrator is signed in and the site is registered.

**Outcome** — The tool displays the next run time, identifies invalid settings or reports that it could not save the schedule.

**Proposed design** — Multiple sites can share a schedule. Each site can have at most one schedule.

![Configuring an export schedule](schedule-configuration-high-level.svg)

#### Manual export

**Goal** — Allow an editor to request publication of a new static copy of their site.

**Preconditions** — The editor is signed in and has permission to publish the configured site.

**Flow** — The tool accepts the request, fetches the content, generates a static copy and publishes it. The editor can check the result once background processing finishes.

**Failures** — Retrieval, generation or publication can fail. The tool records the outcome and the cause of the failure. The last published version must remain available.

![Manual export, including success and failure paths](manual-export-high-level.svg)

#### Scheduled export

**Goal** — Update the public copy automatically when the export is due.

**Preconditions** — The site and its schedule are configured.

**Flow** — The schedule triggers a background request. Under the proposed design, a complete check can skip publication if nothing has changed and no manual request forces a full export.

**Failures** — If retrieval, generation or publication fails, the last published version remains available.

![Scheduled export, including success and failure paths](scheduled-export-high-level.svg)

### Detailed sequences

## Class diagram

## Database schema

[View the data model and its DBML source](../database/README.md)
