# 0019 · Add OAuth2 scope administration

[Task](0019_TASK.md) · Phase 3 · [MVP administration](../PRODUCT_CONTEXT.md#43-first-mvp-boundary)

## Current revision

Revision 1 · 2026-12-30 · Initial proposed Ready scope

## Execution steps

- [ ] [Agent] Inspect the existing registered-client model and implement a scope catalog with validated persistence, service and Admin API contracts.
- [ ] [Agent] Make the required initial scopes available through the existing initialization path and connect client scope references without changing token behavior.
- [ ] [Agent] Add focused success and negative tests, update API/UI documentation as applicable, and record validation evidence in the delivery PR body.
- [ ] [Reviewer] Independently verify persistence, reference validation, compatibility and applicable quality gates.

## Dependencies and readiness checks

The task depends on the merged users/clients/roles administration foundation and can proceed independently of the merged signing-key planning contract #15 and active client-secret implementation #17. The approved MVP contract is sufficient: it explicitly requires scope administration and named initial scopes. No unresolved product or architecture decision blocks the planning contract.

Before implementation, re-read main and check for an existing scope implementation or PR. Preserve current registered-client behavior and do not add DDL, migrations or dependencies. Keep token claims, consent and protocol endpoints for separate tasks.

## Acceptance scenarios

| Scenario | Expected outcome |
| --- | --- |
| Create valid scope | Scope persists and is returned with its stable identifier. |
| Duplicate or malformed name | Request is rejected with a documented, non-sensitive error. |
| Unknown client scope reference | Client write is rejected; existing data is not partially changed. |
| Required initial scopes | `openid`, `profile` and `email` are available after initialization and restart. |
| Existing clients | Non-scope fields and existing endpoint behavior remain compatible. |
| Scope deletion/update | References are protected or updated explicitly; no dangling client scope is silently created. |

## Risks

Scope names may later affect claims and consent. This task must keep the catalog contract deliberately narrow so later protocol work can make those decisions explicitly. Any incompatible persistence representation requires a Decision Request before implementation.
