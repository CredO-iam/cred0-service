# 0027 · MVP token lifecycle design

[Task](0027_TASK.md) · Phase 2 / M0.4 · [Product Context §4.3](../PRODUCT_CONTEXT.md#43-first-mvp-boundary)

## Current revision

Revision 1 · 2027-01-02 · Initial proposal under the [approved M0 revision](https://github.com/CredO-iam/cred0-service/pull/20#issuecomment-8259956182)

## Execution steps

- [x] [Advisor] Answer [Q1 and Q2](0027_DECISION_REQUEST.md) with attributable technical evidence.
- [x] [Agent] Analyst verifies both answers and records the decisions, date and source in the [decision request](0027_DECISION_REQUEST.md).
- [ ] [Agent] Developer delivers the ADR and links it from Product Context. Document policy bounds, UserInfo validation, registration and legacy cutover, refresh-family state and transactional behavior, and the key-retention example. Walk the scenarios in the task using a fixed clock.
- [ ] [Reviewer] Verify decision fidelity, standards and framework fit, compatibility, links, whitespace and scenario coverage.

## Risks and readiness checks

Existing settings may differ from the selected defaults. Use the client mappers and the Spring version pinned by the build to identify compatibility and implementation prerequisites. Verify whether framework token replacement supplies the required family state and concurrency guarantees. Independent planning review and merge release the ADR task. Runtime checks belong to the implementation task.
