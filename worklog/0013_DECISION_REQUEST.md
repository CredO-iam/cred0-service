# 0013 · RSA signing key decisions

## Question and context

Please confirm or amend each proposal on the draft PR for [task 0013](0013_TASK.md). [ADR 0012](../core/doc/adr/0012-public-url.md) already fixes the issuer. The [MVP](../PRODUCT_CONTEXT.md#43-first-mvp-boundary) requires external RSA signing material and public JWKS.

## Why a decision is required

Key provisioning affects deployment and startup. Rotation affects clients that cache public keys and must continue verifying outstanding tokens.

## Current assumptions and options

Operators control key provisioning. Token lifetime and clock skew remain separate choices.

| Item | Recommendation and trade-off | Alternative and trade-off |
| --- | --- | --- |
| 1. Provisioning | Mount a persistent read-only private key file and configure its path. Fail startup if missing or invalid. Document one-time local generation. Operators must protect and provision the file. | An external signing service keeps the private key outside the application but introduces a runtime service dependency. |
| 2. Rotation | Publish both public keys, allow caches to refresh, then switch the signing key. Retain the old public key until the last token signed with it expires plus clock skew. Manual coordination is required. | Automated rotation reduces manual steps but needs monitoring and recovery controls. |

## Recommendation, impact and blocking scope

Adopt both recommendations for the MVP. These decisions were prerequisites for the key lifecycle ADR, signing and JWKS implementation. Independent administration work can proceed. See the [scenario matrix](0013_TASK_PLAN.md) and Product Context §§4.3 and 10.

## Verified technical answers

- **Q1 — Provisioning (2026-12-29):** Use a persistent, read-only RSA private-key file configured externally. Fail startup when it is missing, unreadable or invalid, without logging key material. Source: [Advisor answer on PR #15](https://github.com/CredO-iam/cred0-service/pull/15#issuecomment-8201063767).
- **Q2 — Rotation (2026-12-29):** Rotate manually. Publish the new public key with a distinct `kid` beside the old key, allow JWKS caches to refresh, switch signing, and retain the old public key until the last token using it expires plus the allowed clock skew. Source: [Advisor answer on PR #15](https://github.com/CredO-iam/cred0-service/pull/15#issuecomment-8201063767), citing [OpenID Connect Core §10.1.1](https://openid.net/specs/openid-connect-core-1_0.html#RotateSigKeys).

## Propagation status

Verified technical answers are propagated to the task and plan. [ADR 0013](../core/doc/adr/0013-signing-keys.md) and [Product Context](../PRODUCT_CONTEXT.md#43-first-mvp-boundary) now record both answers. Runtime verification follows during implementation.
