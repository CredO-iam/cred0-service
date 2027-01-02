# 0029 · Actuator management access and probes

2027-01-02 · Open technical question · [Task](0029_TASK.md) · [Plan](0029_TASK_PLAN.md)

## Q1 · Management access and probe design

[MVP §4.3](../PRODUCT_CONTEXT.md#43-first-mvp-boundary) requires Spring Actuator health, info and metrics. [Main's Spring Boot build](../core/build.gradle.kts) has no Actuator starter. The [existing application security](../core/src/main/java/io/cred0/core/security/SecurityConfig.java) and [development proxy](../deploy/nginx/default.conf) do not define a management access boundary.

For the pinned Spring Boot version and CredØ's local and Compose deployments, which binding, endpoint exposure, and access strategy should the ADR specify for health probes and operator access to info and metrics? Identify the management and application listeners, safe default access, probe placement, and how to verify useful readiness while keeping health details, credential-bearing data and other management surfaces private.

Compare a separate management listener reachable only from the host or private deployment network with same-listener restricted routing and a separate management authorization rule. Prefer a separate private listener if probes and operator collection can reach it without publishing it on the application path. Account for the eventual PostgreSQL readiness gate and avoid a dependency on the still-pending Admin API authorization design. Cite directly applicable Spring Boot guidance and distinguish defaults from proposed CredØ configuration.

**Owner:** Advisor for the technical answer. Analyst records and verifies the decision before proposing the design task Ready.
