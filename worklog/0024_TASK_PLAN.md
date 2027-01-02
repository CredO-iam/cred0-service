# 0024 · PostgreSQL persistence and schema lifecycle

[Task](0024_TASK.md) · Phase 2 · [MVP PostgreSQL requirement](../PRODUCT_CONTEXT.md#43-first-mvp-boundary) · [M0.5](MILESTONES.md#m0-stages)

## Current revision

Revision 1 · 2027-01-02 · Initial proposal for technical advice and review.

## Execution

- [ ] [Analyst] Verify the Advisor's answer to Q1 against the repository constraints and record the dated source in the task. Bring the proposed contract to an independent planning review.
- [ ] [Developer] Once the plan merges Ready, deliver a PostgreSQL persistence ADR and resolve the corresponding Product Context question. Specify configuration inputs, profile boundaries, volume expectations, and the schema lifecycle.
- [ ] [Developer] Define a handoff for a later deployment task with reproducible checks for first startup, restart with retained data, an incompatible schema and an unavailable database.
- [ ] [Reviewer] Verify traceability, supported lifecycle, examples, local links and whitespace on the delivery head.

## Scenario matrix

| Scenario | Design evidence expected |
| --- | --- |
| Fresh PostgreSQL volume | Document initialization and when the backend becomes usable. |
| Restart with same volume | Existing user and client records remain available. Document a restart procedure and what to compare. |
| Incompatible existing schema | Fail without destructive recreation. Provide an actionable diagnostic and recovery boundary. |
| PostgreSQL unavailable | The planned deployment reports an unavailable backend. Define how to observe and recover readiness. |
| Repeatable development | Define where H2 remains usable and how the MVP PostgreSQL configuration is selected explicitly. |

## Readiness and risk

Q1 is the only decision blocking this planning contract. Keep the approved M0.5 scope and avoid implicit production schema updates or reliance on temporary H2 as evidence. No dependency, runtime, permission or environment change is part of this design task.
