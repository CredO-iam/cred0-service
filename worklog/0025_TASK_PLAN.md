# 0025 · Admin API authentication and authorization design

[Task](0025_TASK.md) · Phase 2 · [MVP Admin API](../PRODUCT_CONTEXT.md#43-first-mvp-boundary) · [M0.2 and M0.6](MILESTONES.md#m0-stages)

## Current revision

Revision 2 · 2027-01-02 · Verified technical advice recorded. Q1 specifies form login with protected sessions. Q2 specifies direct grants of the reserved role.

Revision 1 · 2027-01-02 · Initial proposal for technical advice and review.

## Execution

- [x] [Analyst] Verify [Q1 and Q2](https://github.com/CredO-iam/cred0-service/pull/32#issuecomment-8299873618) against the product boundary and record their dated sources in the task.
- [ ] [Reviewer] Independently review this planning revision before Developer handoff.
- [ ] [Developer] After the plan merges Ready, deliver the administrator access ADR and record the decision in Product Context.
- [ ] [Developer] Specify the positive and negative acceptance checks, client compatibility and safe handling of bootstrap access for a later implementation task.
- [ ] [Reviewer] Verify decision provenance, bootstrap compatibility, role boundaries, request protections and the scenarios on the delivery head.

## Acceptance scenarios

| Scenario | Design evidence expected |
| --- | --- |
| Fresh bootstrap and existing bootstrap administrator | Enforce a one-time trusted direct grant for fresh installations. Verify an existing bootstrap account by stable ID and check administrative access after direct assignment and cutover. |
| Enabled direct administrator | Allow with a valid session and CSRF context when applicable. Only current admins may assign the reserved role after bootstrap. |
| Ordinary, group-only or lookalike role | Return 403 for authenticated callers without the current direct canonical grant. Cover all paths affecting the reserved role assignment. |
| Disabled account or revoked grant | Reject an existing session for Admin API access. Restart must preserve revocation. |
| Anonymous or expired session | Return 401 from the Admin API. Include an unsafe request with a missing or invalid token to verify precedence. |
| Unsafe request and session lifecycle | Return 403 for a valid session with missing or invalid CSRF context. Verify login rotates the session ID, the cookie has the required attributes, the idle timeout is 15 minutes and POST logout clears and invalidates the session. |
| Existing admin UI and REST client | Obtain and refresh the CSRF token at the documented times. Keep the browser login route and REST cookie-jar flow. Admin UI redirects on 401 and shows a denial on 403. |

## Readiness and risk

Q1 and Q2 are resolved within the approved MVP scope. Release the ADR assignment only after independent planning review and merge. Avoid accidental Bootstrap lockout, implicit administrator grants, credential disclosure and split rules between existing and later Admin API surfaces. Existing OAuth2/OIDC scope and the post-MVP UI milestone remain governed by the approved plan.
