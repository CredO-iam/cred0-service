# 0027 · Token lifecycle decisions

2027-01-02 · Resolved for ADR planning · [Task](0027_TASK.md) · [Plan](0027_TASK_PLAN.md)

## Objective and current assumptions

Specify the MVP policy within existing §4.3 scope. Use Spring-native token settings and existing dependencies. Respect [ADR 0013](../core/doc/adr/0013-signing-keys.md) for safe key overlap and the approved grant set.

## Technical questions

**Q1 · Token format, lifetimes and skew.** Recommend an access-token format and bounded defaults for the authorization code, access token, ID token, refresh token and acceptable skew. Compare self-contained and reference token implications for UserInfo, deployment and existing client settings. State how legacy overrides should be handled and which lifetime contributes to the signing-key retention bound.

**Q2 · Refresh lifecycle.** Recommend refresh eligibility, rotation and reuse handling for clients using Authorization Code with PKCE. Compare framework-supported rotation with reusable refresh tokens and identify any additional state or transactional guarantees needed for concurrent refresh or family invalidation. State the expected Client Credentials behavior and describe protocol errors without including credential material.

## Q1 · Access tokens, expiration and rollover

The Analyst accepted the [automated PR Advisor answer](https://github.com/CredO-iam/cred0-service/pull/34#issuecomment-8307151655) on 2027-01-02. The defaults and bounds below are CredØ choices.

| Credential | Format | Default | Allowed lifetime |
| --- | --- | --- | --- |
| Authorization code | Opaque and single-use | 60 seconds | 30–300 seconds |
| Access token | RS256 bearer JWT | 5 minutes | 1–15 minutes |
| ID token | RS256 JWT | 30 minutes | Fixed |
| Refresh token | Opaque, with an absolute family deadline | 60 minutes from first issue | 15–60 minutes from first issue |

Use the [RFC 9068 JWT access-token profile](https://www.rfc-editor.org/rfc/rfc9068.html#section-2) for locally verifiable access tokens. Reference tokens provide centralized status at the cost of a lookup. Verify access-token type, signature with the configured algorithm, exact issuer, the expected resource audience and time claims at UserInfo. Require an active user authorization and the `openid` scope. Use the Bearer challenge and distinguish invalid tokens from a valid token with insufficient scope. [RFC 9068 §4](https://www.rfc-editor.org/rfc/rfc9068.html#section-4) · [OIDC Core §5.3](https://openid.net/specs/openid-connect-core-1_0.html#UserInfo) · [RFC 6750 §3](https://www.rfc-editor.org/rfc/rfc6750.html#section-3).

Reject codes and refresh tokens at their server-side deadlines. Allow a fixed 60 seconds of clock skew for JWT validation and reject expired JWTs at or after `exp + 60 seconds`. Use the latest expiry of every token signed by a retiring key plus the applicable skew. For tokens issued entirely under this policy, the 30-minute ID token makes 31 minutes after the last signing across replicas a conservative bound. Allow more time for any longer-lived legacy issuance. Keep the public key published while the applicable bound is unknown. [ADR 0013](../core/doc/adr/0013-signing-keys.md#manual-rollover-q2).

Use policy defaults for missing settings and preserve compatible overrides. Incompatible values require explicit migration before issuance under the new policy. The ADR must identify which persisted settings are compatible, cover the effect on existing grants, and account for outstanding legacy JWTs during cutover.

## Q2 · Eligibility, rotation and replay

The Analyst accepted the [automated PR Advisor answer](https://github.com/CredO-iam/cred0-service/pull/34#issuecomment-8307151655) on 2027-01-02. Complete the §4.3 access, refresh and ID token journey with an authenticated confidential client registered for Authorization Code with S256 PKCE and refresh. Public clients can perform S256 PKCE and reauthorize when needed. A SPA that needs refresh can use a confidential backend and keep credentials server-side. Client Credentials issues access tokens only. These eligibility choices fit [Spring's SPA guidance](https://docs.spring.io/spring-authorization-server/reference/guides/how-to-pkce.html) and the approved MVP journey. [RFC 6749 §§4.4.3 and 6](https://www.rfc-editor.org/rfc/rfc6749.html#section-4.4.3) · [RFC 9700 §4.14.2](https://www.rfc-editor.org/rfc/rfc9700.html#section-4.14.2).

Consume authorization codes once with an atomic state change. Rotate every successful refresh and retain enough protected, durable state to recognize a consumed token from the same authenticated client and grant. Bind the refresh family to that client, grant, authorized scopes and resources. A refresh can narrow the issued access token's scope. Keep the replacement refresh token's scope equal to the original and retain the family's initial absolute deadline. Serialize consumption and issuance so only one refresh succeeds. A confirmed reuse, including a concurrent submission for the same spent token, commits family revocation before returning `invalid_grant` and requires fresh authorization. Client authentication failures and mismatched clients cannot revoke another client's family. Require reauthorization for legacy grants without adequate replay history. Reusing the same token obscures replay detection. The ADR must distinguish framework token replacement from persisted family revocation and explain the expiry window for access JWTs validated offline. [RFC 6749 §§4.1.2 and 6](https://www.rfc-editor.org/rfc/rfc6749.html#section-6) · [RFC 9700 §4.14.2](https://www.rfc-editor.org/rfc/rfc9700.html#section-4.14.2).

Specify `invalid_grant` for invalid, expired or reused grants and verifier mismatch, `invalid_scope` for scope expansion, and `unauthorized_client` for an authenticated client using a disallowed grant. Failed client authentication is `invalid_client`, with HTTP 401 and the matching challenge when authentication was attempted via the Authorization header. Error responses and logs must omit credential values. [RFC 6749 §5.2](https://www.rfc-editor.org/rfc/rfc6749.html#section-5.2) · [RFC 7636 §4.6](https://www.rfc-editor.org/rfc/rfc7636.html#section-4.6).

## Propagation

The policy is recorded in this decision request and linked from the task and plan. After planning review and merge, the OAuth2/OIDC architecture Developer documents the ADR and links it from Product Context. Runtime persistence, configuration and security acceptance remain implementation work.
