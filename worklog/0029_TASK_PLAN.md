# 0029 · MVP Actuator management boundary

[Task](0029_TASK.md) · [Decision request](0029_DECISION_REQUEST.md) · Phase 2 / [M0.6](MILESTONES.md#m0-stages) · [Product Context §4.3](../PRODUCT_CONTEXT.md#43-first-mvp-boundary)

## Current revision

Revision 1 · 2027-01-02 · Initial planning proposal for technical advice.

## Execution

- [ ] [Agent] Advisor answers Q1. Analyst verifies the answer against the approved contract and main, and links the dated decision in the task and decision request.
- [ ] [Reviewer] Independently verify the proposed Ready handoff before merge.
- [ ] [Agent] Backend/operations architecture Developer records the management boundary and readiness design in core/doc/adr after the reviewed planning merge.
- [ ] [Agent] Developer walks the scenario matrix and documents the dependency, configuration, test and container-network handoff for later implementation.
- [ ] [Reviewer] Verify attribution, security assumptions, scenarios, traceability, whitespace and applicable delivery-head CI.

## Scenario matrix

| Scenario | Design evidence expected |
| --- | --- |
| Internal probe and operator | Reproducible request path and expected responses for health, info and metrics. Distinguish probe access and operational details. |
| Public route or caller outside the management boundary | Management endpoints and detailed diagnostics are unavailable, including through the public reverse proxy and published application port. |
| Endpoint outside the allowlist | Additional management surfaces remain unavailable in MVP configuration. |
| Sensitive fixtures | Error, info, health details and metric labels omit credential data, settings dumps and raw user or client identifiers. |
| Persistence unavailable or not safe for readiness | A responsive process can remain live while readiness stays negative. Readiness recovers only after applicable startup and persistence checks pass. |
| Existing app routes | Login, Admin API and protocol route handling stay independent of the management access rules. |

## Risks and readiness

Main currently runs H2 for development, has no Actuator dependency, and provides a proxy-only Compose configuration. The design can proceed independently of the PostgreSQL and Admin API designs. Its runtime handoff must align with the verified deployment lifecycle as it lands. Review separate bindings and effective port publication together. Make new dependency authorization a prerequisite of implementation.
