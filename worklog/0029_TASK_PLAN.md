# 0029 · MVP Actuator management boundary

[Task](0029_TASK.md) · [Decision request](0029_DECISION_REQUEST.md) · Phase 2 / [M0.6](MILESTONES.md#m0-stages) · [Product Context §4.3](../PRODUCT_CONTEXT.md#43-first-mvp-boundary)

## Current revision

Revision 2 · 2027-01-02 · Record the verified [CredØ PR Advisor answer](https://github.com/CredO-iam/cred0-service/pull/37#issuecomment-8311135396) to Q1 and propose the unchanged ADR scope for independent planning review.

Revision 1 · 2027-01-02 · Initial planning proposal for technical advice.

## Execution

- [x] [Agent] Advisor answered Q1. Analyst verified the answer against the approved contract, current main and the pinned Spring Boot documentation, and recorded the dated decision.
- [ ] [Reviewer] Independently verify the proposed Ready handoff before merge.
- [ ] [Agent] Backend/operations architecture Developer records the management boundary and readiness design in `core/doc/adr/` after the reviewed planning merge.
- [ ] [Agent] Developer walks the scenario matrix and documents the dependency, configuration, test and container-network handoff for later implementation.
- [ ] [Reviewer] Verify attribution, security assumptions, scenarios, traceability, whitespace and applicable delivery-head CI.

## Scenario matrix

| Scenario | Design evidence expected |
| --- | --- |
| Internal probe | TLS with certificate verification from the local host or within the core container. Anonymous GET to the two probe paths returns a status-only body. The probe requires no operator credential. |
| Operator access | Dedicated externally configured credentials over verified TLS permit read-only aggregate health, info and the allowed metrics. Missing or invalid operator credentials and an ordinary Admin API session are rejected. |
| Public route or caller outside the management boundary | Management endpoints and detailed diagnostics are unavailable through the public reverse proxy, from other containers and on port `8080`. Verify application HTTP independently of the probe listener. |
| Endpoint outside the allowlist | Additional management surfaces remain unavailable in MVP configuration. |
| Sensitive fixtures | Error, info, health details and metric labels omit credential data, settings dumps and raw user or client identifiers. |
| Persistence unavailable or not safe for readiness | A responsive process stays live at HTTP 200 while PostgreSQL loss yields readiness HTTP 503. Readiness returns to HTTP 200 only after application availability, connectivity, schema/version validation and bootstrap checks pass. |
| Existing app routes | Login, Admin API and protocol route handling stay independent of the management access rules. |

## Risks and readiness

Main currently uses H2, has no Actuator dependency, and provides a proxy-only Compose configuration. The design can proceed independently of the PostgreSQL and Admin API designs. Its runtime handoff must align with the reviewed [PostgreSQL lifecycle plan](0024_TASK_PLAN.md) and its eventual ADR. Review separate bindings and effective port publication together. Make new dependency authorization a prerequisite of implementation.
