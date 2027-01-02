# 0013 · RSA signing key lifecycle

2027-01-02 · Design for the first MVP · [Task](../../../worklog/0013_TASK.md) · [Decision record](../../../worklog/0013_DECISION_REQUEST.md)

## Context and scope

Relying parties cache the issuer's public keys and must verify outstanding
tokens across deployments. This design adopts the two [Advisor answers
of 2026-12-29](https://github.com/CredO-iam/cred0-service/pull/15#issuecomment-8201063767)
from the [reviewed plan](../../../worklog/0013_TASK_PLAN.md). It specifies
future behavior. It introduces no runtime settings or endpoints today.
[ADR 0012](0012-public-url.md) still defines the issuer via `CRED0_PUBLIC_URL`.
Changing a key must never change the issuer.

## Provisioning and startup (Q1)

The operator supplies one persistent RSA private key per active signer
through a read-only mount. All replicas of one issuer use the same active
key outside a controlled switch. The deployment supplies three inputs:

- The path to the active private key file, readable only by the service
  and authorized operators. Keep secret material outside source control,
  images, environment values and diagnostic output.
- A stable, nonempty public identifier (`kid`) for that key. Persist the
  binding across restarts. Never reuse an identifier for different material.
- A public verification set mapping identifiers to public keys, including
  the active key and any staged or retiring keys. Retaining an old public
  entry does not require mounting its private key.

For local development generate an RSA pair once with an established key
management tool, export the public component, assign an identifier and
mount the persisted private file read-only. Keep each environment separate.
Exact property names and file encoding belong to the implementation.

Before serving traffic, load and validate the inputs. Reject a missing,
unreadable, malformed or unsuitable file, duplicate identifiers, private
fields in the public set, or an active public entry that does not match
the signer. Fail startup with a sanitized configuration error. Do not log
file contents, tokens or parser output containing key data. Never generate
a replacement on startup. A restart with unchanged inputs must preserve
the same public material, identifier and issuer.

## Public verification contract

Publish only public verification fields at `GET /oauth2/jwks`. Include
the active identifier in the protected header of each newly signed token.
For example, the following single-key document uses disposable public data.

```json
{
  "keys": [
    {
      "kty": "RSA",
      "use": "sig",
      "kid": "example-a",
      "n": "z1_0ka_wK2lti6-r81ydrzlDpgjvmvkMRw__JORJqKLhGgEeUnJ4l75PhlFHxRSQBVoFx-fCgQPeaML5ekypkUXN7rYR1qyh5LAVu4HxZ3FdXb5hXTc6lkeFP6u1JwnG3xCYl65j6bpIJZv5CQItXM7IhxgVAYirxkt_cNERUs7LYbMlFOPGvNWzTaNU-nn1vOHtB8EvFC6ssRkc4l7fjkDAPVmoZ8Tk8aERLYex9D5JqOGZdKN8tTIKG3cU6Nq-OKwSfBnfqlMfx3KYrxWNh-t8HO8O7NWJuvCYlxYuE904hPxVcUZ8oRNE66JEc1k4oOE0UXUDggngzzdSktulCw",
      "e": "AQAB"
    }
  ]
}
```

## Manual rollover (Q2)

1. Provision B with a fresh identifier. Protect A for controlled rollback.
   Publish A and B on every replica while all signing still uses A.
2. Check the public endpoint through each serving path. Start the wait
   after the last replica publishes both keys. Wait at least the maximum
   supported JWKS cache lifetime including intermediary propagation and
   verify refreshed clients can resolve B. If the bound or visibility is
   unknown, stay on A until refresh is established.
3. Switch signing to B, keeping both public keys available. Check a newly
   issued token carries B's identifier and verifies against B. Recheck a
   still-valid A token against A and verify the issuer is unchanged.
4. Record the last use of A across all replicas. Retire A's public entry
   only after the latest expiry of every A token plus allowed clock skew.
   A conservative bound is last A issuance plus maximum applicable token
   lifetime plus skew. Keep A published when the bound is unknown. Verify
   B again after retirement. Dispose of retired private material under
   the operator's key retention policy.

If publication fails, stop before switching. If the switch fails after B
has signed tokens, restore the previous healthy signer A only if it remains
trusted and available. Keep both keys published, verify new A and existing
B tokens and recompute retirement from the last use of each signer. If no
trusted signer is available, stop issuance and recover the protected key
or use the incident response process. Suspected compromise requires a
separate revocation decision and rules out rollback to the suspect key.

## Trade-offs and verification

External signing services simplify private key isolation but introduce a
runtime dependency. A mounted file keeps deployment small and places
backup and access control on the operator. Manual overlap avoids a rotation
scheduler and requires coordinated cache checks and retirement records.
The sequence follows [OpenID Connect Core §10.1.1](https://openid.net/specs/openid-connect-core-1_0.html#RotateSigKeys).

The implementation must exercise invalid startup inputs, stable restart,
cache overlap, switch, rollback and retirement with test keys. Inspect
public responses and logs for leaks. Token lifetimes and skew values remain
separate policy decisions.
