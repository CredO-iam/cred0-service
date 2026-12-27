# 0012 · Configure the public URL and issuer

[Task](0012_GITHUB_TASK.md) · [MVP, sections 4.3 and 5](../PRODUCT_CONTEXT.md)

## Current revision

Revision 1 · 2026-12-28 · Operator approved a single static public URL per instance.

## Execution steps

- [x] [Agent] Record the decision, startup contract and reverse proxy example.
- [x] [Agent] Bind and validate the public URL and supply the exact issuer to Spring Security.
- [x] [Agent] Verify production rejection cases, local defaults, overrides and request independence with Java 21.

## Risks and readiness checks

Spring Authorization Server is already present. Keep the development fallback out of
packaged defaults. Reject ambiguous URL components instead of rewriting issuer identity.
Task 0011 is reserved separately. No dependency on signing keys or new endpoints.
