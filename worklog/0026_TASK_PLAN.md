# 0026 · Persistent signing and public JWKS

[Task](0026_TASK.md) · Phase 3 / M0.3 · [Product Context §4.3](../PRODUCT_CONTEXT.md#43-first-mvp-boundary)

## Current revision

Revision 1 · 2027-01-02 · Initial scope from [ADR 0013](../core/doc/adr/0013-signing-keys.md), [design delivery #28](https://github.com/CredO-iam/cred0-service/pull/28) and the [approved M0 revision](https://github.com/CredO-iam/cred0-service/pull/20#issuecomment-8259956182)

## Execution steps

- [ ] [Agent] Add external signer and public-set configuration in `core`. Verify sanitized failure for missing, unreadable, malformed, unsuitable, duplicate, private or mismatched inputs.
- [ ] [Agent] Connect the active signer and public verification set to the existing Spring authorization-server integration. Verify stable restart, exact issuer and public-only HTTP JWKS with test inputs.
- [ ] [Agent] Run the ADR scenario matrix with test keys. Verify prepublish, switch, handling of still-valid earlier tokens, rollback and retirement.
- [ ] [Agent] Document mount, inputs, readiness and verification in README and core docs. Run focused and full tests, check links and whitespace and record exact delivery-head CI.
- [ ] [Reviewer] Independently verify the security contract, issuer compatibility and scenario evidence before merge.

## Risks and readiness checks

Loss or premature retirement invalidates tokens. A public response or error could expose private material. Cover both with the ADR's tests and sanitized error assertions. Design and issuer are merged. Production policy values follow their own decision records.
