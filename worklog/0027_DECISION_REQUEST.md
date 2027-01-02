# 0027 · Token lifecycle decisions

2027-01-02 · Awaiting Advisor · [Task](0027_TASK.md) · [Plan](0027_TASK_PLAN.md)

## Objective and current assumptions

Specify the MVP policy within existing §4.3 scope. Use Spring-native token settings and existing dependencies. Respect [ADR 0013](../core/doc/adr/0013-signing-keys.md) for safe key overlap and the approved grant set.

## Technical questions

**Q1 · Token format, lifetimes and skew.** Recommend an access-token format and bounded defaults for the authorization code, access token, ID token, refresh token and acceptable skew. Compare self-contained and reference token implications for UserInfo, deployment and existing client settings. State how legacy overrides should be handled and which lifetime contributes to the signing-key retention bound.

**Q2 · Refresh lifecycle.** Recommend refresh eligibility, rotation and reuse handling for clients using Authorization Code with PKCE. Compare framework-supported rotation with reusable refresh tokens and identify any additional state or transactional guarantees needed for concurrent refresh or family invalidation. State the expected Client Credentials behavior and describe protocol errors without including credential material.

## Decision and propagation

Pending a dated, attributable Advisor response. The Analyst owns recording decisions in these files and checking consistency with the approved scope. The answers block only the token-lifecycle design handoff. Material product conflicts follow [harness §36](../ENGINEERING_HARNESS.md#36-escalation-and-approval-rules).
