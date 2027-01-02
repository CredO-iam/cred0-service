# 0025 · Admin API authentication and authorization design

[Task](0025_TASK.md) · Phase 2 · [MVP Admin API](../PRODUCT_CONTEXT.md#43-first-mvp-boundary) · [M0.2 and M0.6](MILESTONES.md#m0-stages)

## Current revision

Revision 1 · 2027-01-02 · Initial proposal for technical advice and review.

## Execution

- [ ] [Analyst] Verify answers to Q1 and Q2 against the product boundary, record their dated sources in the task and request independent review.
- [ ] [Developer] After the plan merges Ready, deliver the administrator access ADR and record the decision in Product Context.
- [ ] [Developer] Specify the positive and negative acceptance checks, client compatibility and safe handling of bootstrap access for a later implementation task.
- [ ] [Reviewer] Verify decision provenance, bootstrap compatibility, role boundaries, request protections and the scenarios on the delivery head.

## Acceptance scenarios

| Scenario | Design evidence expected |
| --- | --- |
| Existing bootstrap administrator | Document the supported authorization path and a check for continuous access. |
| Ordinary application user | Document the denial outcome for administrative resources even if the user has authenticated. |
| Anonymous or expired session | Document the Admin API behavior and the supported authentication flow. |
| State-changing request | Define the required context and protections and the expected rejection when requirements fail. |
| Existing admin UI and REST client | Document compatibility and the checks for each client affected by the eventual design. |

## Readiness and risk

Q1 and Q2 are required before Ready. Avoid accidental Bootstrap lockout, implicit administrator grants, credential disclosure and split rules between existing and later Admin API surfaces. Existing OAuth2/OIDC scope and the post-MVP UI milestone remain governed by the approved plan.
