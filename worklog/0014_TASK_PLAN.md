# 0014 · Protect registered-client secrets

[Task](0014_TASK.md) · Phase 3 · [MVP client and credential contract](../PRODUCT_CONTEXT.md#43-first-mvp-boundary)

## Current revision

Revision 1 · 2026-12-28 · Initial proposed Ready scope

## Execution steps

- [x] [Agent] Make a supplied registered-client secret write-only at the Admin API boundary, encode it with the existing `PasswordEncoder` before persistence, and preserve the stored encoded value when an update omits a replacement.
- [x] [Agent] Align the existing client administration UI with the write-only contract: never prefill a secret from a response, submit a replacement only when entered, and explain that a blank edit preserves the current secret.
- [x] [Agent] Verify response redaction, encoded persistence, preserve-and-replace update behavior and UI compilation; document the contract and delivery evidence without exposing credential values.

Implementation and acceptance evidence are recorded in [PR #17](https://github.com/CredO-iam/cred0-service/pull/17).

## Risks and readiness checks

The approved MVP contract already requires a protected client secret where applicable and forbids client secrets in Admin API responses and logs. The current backend returns `RegisteredClient.clientSecret` through one shared request/response DTO, and the current UI reads that response field during edit. This task corrects that drift without changing approved behavior.

The existing Spring Security `PasswordEncoder` bean is the encoding dependency; selecting a new algorithm, adding a library or introducing secret generation is not part of this task. A supplied nonblank secret is encoded exactly once. For an existing client, an omitted or blank secret preserves the stored encoded value, while a nonblank value replaces it after encoding. Response DTOs have no secret member. Existing non-secret fields and endpoint behavior remain compatible.

Dependencies are the merged client CRUD foundation and the existing password encoder. There is no dependency on task 0013, signing keys, JWKS or token issuance. No unresolved product or architecture decision blocks the outcome, so the proposed status is Ready. Before implementation, recheck main for an equivalent claim and reserve `implement/0014` from the reviewed merged contract.

Affected implementation paths are expected under `core/src/main/java/io/cred0/core/clients`, corresponding backend tests, `admin-ui/src/components/ClientsPage.vue`, `admin-ui/src/components/clients/ClientForm.vue`, and the registered-client API documentation. Do not change unrelated mapper tests, protocol endpoints, persistence schema, dependencies, signing-key work or deployment configuration.
