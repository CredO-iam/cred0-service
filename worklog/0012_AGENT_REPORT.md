# 0012 · Agent report

[Task](0012_GITHUB_TASK.md) · [Plan](0012_TASK_PLAN.md) · Codex · 2026-12-28 · Merged · Full-suite verification pending

## 2026-12-28 · Implementation and validation

Added [ADR 0012](../core/doc/adr/0012-public-url.md), operator guidance, profile
defaults, origin validation and a fixed Spring Security issuer. Reviewed the
configuration for header dependence, mixed profiles, credential disclosure and
origin ambiguity. Parser exceptions are discarded. No endpoint or proxy trust
changes. Signing keys, discovery and end-to-end protocol acceptance remain future work.

Ran in core with Corretto 21 and Gradle 9.4.0. Restored the ignored wrapper JAR
locally from the matching installed Gradle distribution.

- Baseline cc7b897 and delivery `./gradlew test` both failed only
  `GroupEntityMapperTest.toResponseDtoMapsRelationshipIds` and
  `RoleEntityMapperTest.toResponseDtoMapsRelationshipIds`. Baseline passed 51/53,
  delivery passed 85/87. Existing tests and mappers were left intact.
- `./gradlew test --tests '*IssuerConfigurationTest' --tests '*PublicUrlTest'`
  passed 34/34 with an external URL in the shell. Covered exact issuer,
  request headers, development fallback, invalid origins and startup rejection.
- `./gradlew bootJar` succeeded. On loopback with an ephemeral port,
  `./gradlew bootRun` started in dev without a URL. Running the JAR without
  profiles or a URL exited 1 with CRED0_PUBLIC_URL guidance. Setting
  `CRED0_PUBLIC_URL=https://auth.example.com:8443` allowed startup.

At handoff, review and full-suite verification were pending.

## 2026-12-29 · Delivery reconciliation

[PR 14](https://github.com/CredO-iam/cred0-service/pull/14) merged into main on 2026-12-28. The issuer is implemented. All 34 focused tests passed. The full run passed 85 of 87 tests with the two baseline mapper failures. Keep verification outstanding and exclude this delivery from implementation dispatch.
