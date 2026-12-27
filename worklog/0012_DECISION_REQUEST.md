# 0012 · Issuer and RSA key lifecycle

## Question

Please approve or amend items 1–3 individually in the draft planning PR. A single confirmation covers all three recommendations.

## Context

[Task 0012](0012_TASK.md) prepares the contract for an instance with a single issuer and externally configured RSA signing material.

## Why a Decision Is Required

The choices determine client trust, deployment configuration and whether already issued tokens remain verifiable during rotation.

## Current Assumptions

Operators control the public address and key provisioning. Token lifetime and clock skew values remain open.

## Options, advantages and disadvantages

| Item | Recommended option and cost | Alternative and cost |
| --- | --- | --- |
| 1. Issuer | Configure a fixed HTTPS `CRED0_ISSUER`. Allow exactly `http://localhost:8080` for local development. Operators must supply the public address. | Derive the address from trusted proxy configuration. This requires explicit header trust rules. |
| 2. Signing key | Configure a read-only external RSA private key file. Fail startup if missing or invalid. Operators provision and protect the file, with one-time local generation. | Use an external signing service. This adds service access and availability requirements. |
| 3. Rotation | Publish the next public key before signing, wait for cache refresh, switch the active `kid` and retain the prior public key until every old token expires plus clock skew. Operators coordinate each step. | Automated rollover reduces manual steps and requires scheduling, monitoring and recovery behavior. |

## AI Recommendation

Adopt the three recommended options for predictable restarts and a documented manual procedure within the MVP.

## Impact

Client configuration stays stable across proxy changes. A deployment needs a persistent key and a way to publish overlapping public keys.

## Affected Requirements, Architecture, and Tasks

[Product Context](../PRODUCT_CONTEXT.md) §§4.3, 5 and 10, [plan 0012](0012_TASK_PLAN.md), the future issuer ADR and subsequent protocol tasks.

## Blocking Scope

Hold issuer-dependent Discovery, JWKS and token signing work. Independent administration, testing and storage tasks can proceed.

## Mentor Decision

Pending moderator response. The Planner will link the response and record the selected option for each item.

## Decision Date

Pending.

## Propagation Status

Blocked pending the decision. Record changes in the task and plan before review, then in Product Context and the ADR during delivery.
