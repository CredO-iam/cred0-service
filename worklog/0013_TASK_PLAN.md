# 0013 · Specify provisioning and rollover of RSA signing keys

[Task](0013_TASK.md) · Phase 2 · [MVP operations](../PRODUCT_CONTEXT.md#administration-persistence-and-operations)

## Current revision

Revision 2 · 2026-12-30 · Verified Advisor answers incorporated; reviewed and merged in [PR #15](https://github.com/CredO-iam/cred0-service/pull/15) on 2026-12-30.

## Execution steps

- [x] [Advisor] Confirm both technical options; record the dated source in the decision record.
- [x] [Agent] Reconcile the task and plan with the answers, clear blockers and request independent review.
- [x] [Reviewer] Review the planning contract and traceability.
- [ ] [Developer] After planning merge, deliver the ADR and Product Context update with a separate review.
- [ ] [Agent] Verify decision traceability, examples, links and staged whitespace. Record evidence in the delivery report.

## Risks and readiness checks

Both decisions must be settled before Ready. The proposed design must account for these cases.

| Scenario | Expected design outcome |
| --- | --- |
| Missing, unreadable or malformed private key | Startup fails with a diagnostic free of key material. |
| Restart with the same configuration | Public key and key ID remain stable. The issuer follows ADR 0012. |
| Publication before rollover | Both public keys have distinct IDs. Specify the cache refresh wait before switching. |
| Signing key switch | New tokens use the new ID. Previously issued tokens can still be verified. |
| Retirement or failed switch | Specify the expiry and clock skew guard, rollback steps and how to verify recovery. |
| Public responses and logs | JWKS contains public verification material only. Logs omit private key contents. |

Use symbolic lifetime and skew bounds until the token policy is approved. Verify runtime behavior in the follow-up implementation tasks.
