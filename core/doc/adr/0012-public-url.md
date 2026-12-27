# 0012 · Public origin as issuer

Accepted 2026-12-28 · [Task](../../../worklog/0012_GITHUB_TASK.md) · [Security domain](../../../PRODUCT_CONTEXT.md#5-deployment-and-security-domain-model)

## Context

An internal HTTP listener can sit behind a TLS proxy. The externally visible identity
must remain stable across requests. Each instance has one security domain.

## Decision

Use CRED0_PUBLIC_URL as the complete issuer in AuthorizationServerSettings.
Preserve the configured string, including an explicit port. Require a root HTTPS
origin. Only the sole dev profile permits HTTP on localhost. Reject invalid values
at startup. See the [operator contract](../../../README.md#public-url-and-issuer).

A request-derived issuer would depend on proxy trust and host headers. A second
issuer variable would allow the public origin and the identity to drift apart.
Use one setting for this release.

## Consequences

The operator must configure external routing separately and coordinate any issuer
change with relying parties. Deployment under a path prefix requires a separate
routing decision. Future discovery metadata and ID tokens must agree exactly with
the configured issuer as specified in [OIDC Discovery](https://openid.net/specs/openid-connect-discovery-1_0.html#ProviderMetadata).
This decision does not activate protocol endpoints or establish proxy trust.
