## Title

0012 · Static public URL and issuer · [Plan](0012_TASK_PLAN.md), revision 1

## Parent Phase / Horizon

[MVP security domain](../PRODUCT_CONTEXT.md#5-deployment-and-security-domain-model)
and [protocol follow-up](0009_AGENT_REPORT.md).

## Background / Context

A proxy can expose a different host and scheme from the internal listener.

## Goal

Give each instance one configured issuer independent of incoming requests.

## Scope

### In Scope

Public URL validation, development defaults, issuer settings and operator guidance.

### Out of Scope

Keys, protocol endpoints, email delivery, Admin UI, proxy trust and path prefixes.

## Detailed Implementation Requirements

Use core configuration and security classes, application.yaml and existing Gradle tasks.
Require CRED0_PUBLIC_URL as an HTTPS origin with optional port 1–65535.
Allow HTTP localhost only in development. Fail startup without echoing invalid input.
Keep bootRun usable. Document packaged startup changes in README and the product decision in an ADR.

## Dependencies and ownership

Backend Agent owns implementation and verification using existing Spring dependencies.

## Acceptance Criteria

- [x] [Agent] Local bootRun defaults to http://localhost:8080.
- [x] [Agent] A configured origin including its port reaches AuthorizationServerSettings unchanged regardless of headers.
- [x] [Agent] Missing production configuration, insecure and malformed origins prevent startup.

## Validation Plan

Run ./gradlew test in core with Java 21. Check URL boundaries in unit tests and
configuration binding, startup failure and issuer selection in Spring contexts.

## Assumptions / Open Decisions

Only a dedicated dev profile grants local HTTP. Changing identity requires a restart
and coordinated client configuration.

## Definition of Done

[Report](0012_AGENT_REPORT.md) records checks, security review and delivery status.
Require passing checks and review before closure.
