# 0012 · Define issuer and signing key behavior

[Task](0012_TASK.md) · Phase 2 · [First MVP](../PRODUCT_CONTEXT.md#43-first-mvp-boundary)

## Current revision

Revision 1 · 2026-12-28 · Proposed scope awaiting [moderator decisions](0012_DECISION_REQUEST.md).

## Execution steps

- [ ] [Operator] Confirm or amend each issuer, provisioning and rotation proposal in the draft planning PR.
- [ ] [Agent] Capture the dated answer and source, resolve blockers and submit the planning contract for independent review.
- [ ] [Agent] After planning merge, document the approved choices, trade-offs and operational procedure in the ADR and Product Context.
- [ ] [Agent] State inputs and expected results for each scenario below. Review decisions, links, example fields and staged whitespace. Record delivery evidence.

## Risks and readiness checks

[0004](0004_GITHUB_TASK.md) establishes the MVP. All three decisions must be settled before Ready. The following checks describe the recommended design and must be reconciled with the actual decision.

| Scenario | Proposed expected result |
| --- | --- |
| External HTTPS issuer behind a proxy with changed host headers | Discovery and future token issuer stay bound to the configured value. The advertised JWKS URL uses the public address. |
| Local development and invalid issuer input | Allow exactly `http://localhost:8080` for local HTTP. Reject other HTTP issuers and malformed configuration. |
| Missing, unreadable or malformed RSA private key | Startup fails with a diagnostic that excludes key material. |
| Restart with unchanged configuration | Issuer, public key and key ID remain identical. JWKS contains only public verification data. |
| Rollover with cached JWKS | Publish both public keys and allow cache refresh before switching signing keys. Retain the old public key through the last old token's expiry plus allowed clock skew. |

These are design review checks. The follow-up implementation task must run protocol and restart tests.
