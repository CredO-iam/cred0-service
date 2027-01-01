# CredØ first MVP milestone plan

Revision 2 · 2026-12-30 · Analyst revision after Mentor feedback on PR #20 · Approved 2026-12-31 via PR #20 comment #8259956182

The Mentor's feedback on PR #20 (2026-12-29) establishes that achievement of the MVP goals is M0, with stages such as M0.1, M0.2 and so on; M1 and later begin after MVP completion. This revision groups the former MVP work under M0 stages and reserves later milestones for post-MVP scope. The approval is retained in PR #20 and its merge record. A further material change requires a new revision and fresh approval. Existing work can continue under the [MVP contract](../PRODUCT_CONTEXT.md#43-first-mvp-boundary).

## Proposed outcomes

| Milestone | Exit checks | Dependencies |
| --- | --- | --- |
| M0 · First MVP delivery | The complete Product Context §4.3 developer journey works on a fresh deployment: administration, Authorization Code with PKCE, token exchange, JWKS validation, UserInfo, restart persistence and documented acceptance evidence. | Approved MVP contract; stages M0.1–M0.6 below |
| M1 · Admin UI | The follow-up administrative UI provides supported workflows over the REST-first Admin API, with browser validation and operator documentation. | M0; UI scope and acceptance contract |
| M2 · Hosted shared administration | Free hosted users can manage only their owned OAuth2 clients through the common SaaS portal, with ownership enforcement and documented isolation boundaries. | M0; hosted product design |
| M3 · Isolated hosted instances | Paid customers can provision and open an isolated CredØ instance from the common portal, with instance lifecycle and recovery evidence. | M2; deployment and operations design |
| M4 · Spring-native extension surface | The supported extension points are documented and demonstrated without introducing a universal proprietary plugin ecosystem. | M0; architecture decision |
| M5 · Additional protocol modules | A separately approved protocol module, such as SAML, is delivered with its own contract and interoperability evidence. | M0; module-specific approval |
| M6 · Product release hardening | A release candidate satisfies the relevant security, operations, compatibility, documentation and recovery gates for the approved post-MVP scope. | M1–M5 as applicable; release scope approval |

### M0 stages

- **M0.1 · Engineering workflow:** trace one task through planning, independent review, implementation, checks and merge; verify repeated passes do not create duplicates.
- **M0.2 · Identity administration:** cover users, clients, roles and scopes, including enabled state, password hashing, protected client secrets, redirect URIs and role assignment.
- **M0.3 · Issuer and public keys:** verify discovery, configured issuer, JWKS public-only responses, stable key identity and documented rollover.
- **M0.4 · OAuth2 and OIDC:** demonstrate Authorization Code with PKCE, login, authorization, token exchange, refresh, Client Credentials, required claims and UserInfo.
- **M0.5 · Persistent deployment:** start the application and PostgreSQL with `docker compose up`, verify data survives restart and document configuration and schema versioning.
- **M0.6 · Security, operations and acceptance:** verify access controls, redaction, external secrets, Actuator endpoints, audit events, negative paths, quick start and integration examples.

## Current evidence and sequencing

The [worklog](worklog.md) records initial administration and the MVP boundary.
[Login audit](0009_AGENT_REPORT.md) and [issuer validation](0012_AGENT_REPORT.md)
have focused test evidence. The issuer report also records two failing mapper
tests. [Compose](../docker-compose.yml) currently starts the proxy alone.

Advance M0.2, M0.3 and M0.5 in parallel where their dependencies permit. Start
M0.6 checks as evidence becomes available. Require linked acceptance evidence
before marking M0 complete. M1–M6 are post-MVP and remain subject to their own
scope and approval.
