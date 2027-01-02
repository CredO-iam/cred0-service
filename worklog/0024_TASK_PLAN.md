# 0024 · PostgreSQL persistence and schema lifecycle

[Task](0024_TASK.md) · Phase 2 · [MVP PostgreSQL requirement](../PRODUCT_CONTEXT.md#43-first-mvp-boundary) · [M0.5](MILESTONES.md#m0-stages)

## Current revision

Revision 2 · 2027-01-02 · Verified technical advice recorded. Q1 specifies Hibernate create-only initialization for a verified empty schema and validation for subsequent starts.

Revision 1 · 2027-01-02 · Initial proposal for technical advice and review.

## Execution

- [x] [Analyst] Verify [Q1](https://github.com/CredO-iam/cred0-service/pull/31#issuecomment-8299869892) against the repository rules and record the dated decision in the task.
- [x] [Reviewer] [Independently reviewed revision 2](https://github.com/CredO-iam/cred0-service/pull/31#pullrequestreview-6588634313) before Developer handoff.
- [x] [Developer] Once the plan merges Ready, deliver a PostgreSQL persistence ADR and resolve the corresponding Product Context question. See [ADR 0024](../core/doc/adr/0024-postgresql-persistence.md). Specify configuration inputs, profile boundaries, volume expectations, and the schema lifecycle.
- [x] [Developer] Define a handoff for a later deployment task with reproducible checks for first startup, restart with retained data, an incompatible schema and an unavailable database.
- [ ] [Reviewer] Verify traceability, supported lifecycle, examples, local links and whitespace on the delivery head.

## Scenario matrix

| Scenario | Design evidence expected |
| --- | --- |
| Fresh PostgreSQL volume | A single initializer verifies the dedicated schema is empty, runs Hibernate create-only, validates and writes version 1 last. Normal startup validates before bootstrap and readiness. |
| Restart with same volume | Supported version and successful validation allow readiness. Compare user and client IDs before and after restart. |
| Partial, unversioned nonempty or incompatible schema | Remain unready without writing or recreating data. Provide an actionable, credential-free diagnostic. |
| PostgreSQL unavailable | Stay unready. Observe readiness recovery after connectivity returns and the same validation gates pass. |
| Recovery | Verify restore to a separate volume with the matching application version. Document the same-schema restart boundary. |
| Repeatable development | Define where H2 remains usable and how the MVP PostgreSQL configuration is selected explicitly. |

## Readiness and risk

Q1 is resolved within approved M0.5 scope. Release the ADR assignment only after independent review and merge. Reject automatic schema mutations on normal startup. Treat the PostgreSQL driver and runtime validation as gates for later implementation. No dependency, runtime, permission or environment change is part of this design task.
