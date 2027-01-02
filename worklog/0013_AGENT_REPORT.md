# 0013 · Signing key lifecycle

[Task](0013_TASK.md) · [Plan](0013_TASK_PLAN.md) · Developer · Pending independent review

## 2027-01-02 · Design delivery

- Traced both [Advisor decisions](0013_DECISION_REQUEST.md) from [#15](https://github.com/CredO-iam/cred0-service/pull/15)
  through [ADR 0013](../core/doc/adr/0013-signing-keys.md) and Product Context
  §§4.3 and 10. Preserved the issuer contract from ADR 0012.
- Q1 covers external provisioning, error handling and stable restarts. Q2
  covers public overlap, cache propagation, the signing switch, old-token
  verification, expiry plus skew, rollback and recovery checks. A failed
  switch still requires retention of B if it issued any tokens.
- In an isolated documentation snapshot, parsed the JSON example with
  Python, checked the public field allowlist, decoded the public parameters
  and constructed an RSA public key. Checked local links, ordered index,
  scenario coverage and staged whitespace with `git diff --cached --check`.
- This delivers the design only. The Reviewer owns independent security
  and architecture review. Future implementation tasks must exercise the
  startup, JWKS and token scenarios. No runtime or dependency changes.
