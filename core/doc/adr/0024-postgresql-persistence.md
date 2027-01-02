# 0024 · PostgreSQL persistence and schema lifecycle

## Context

The [MVP contract](../../../PRODUCT_CONTEXT.md#43-first-mvp-boundary) and
[M0.5](../../../worklog/MILESTONES.md#m0-stages) require PostgreSQL,
documented schema versioning and stable administration data across restart.
At the planning revision, [Compose](../../../docker-compose.yml) runs only
the proxy. [Core configuration](../../src/main/resources/application.yaml)
uses in-memory H2 with Hibernate schema creation. The
[repository DDL rule](../../../AGENTS.md#backend-instructions-core) requires
Hibernate table creation and excludes committed DDL and migrations.

[Task and decision record](../../../worklog/0024_TASK.md) ·
[Reviewed plan](../../../worklog/0024_TASK_PLAN.md) ·
[Q1 resolution](https://github.com/CredO-iam/cred0-service/pull/31#issuecomment-8299869892)

## Deployment boundary

The future Compose MVP path uses an explicitly selected `postgres` profile
and a dedicated application schema in PostgreSQL. The database service owns
a named volume for its data directory. Retain the same logical volume,
database and schema on ordinary restart and container replacement. Give new
installations and restore rehearsals separate volumes. Maintain a database
backup independently of the volume. The development and test path continues
to use H2. Production startup requires PostgreSQL configuration and fails if
it is incomplete.

Proposed settings for the deployment task, with placeholders:

```dotenv
SPRING_PROFILES_ACTIVE=postgres
SPRING_DATASOURCE_URL=jdbc:postgresql://<database-service>:5432/<database>?currentSchema=<dedicated-schema>
SPRING_DATASOURCE_USERNAME=<application-role>
SPRING_DATASOURCE_PASSWORD=<injected-runtime-secret>
```

All components that access the schema, including the initializer and the
normal application, resolve the same configured database and schema. Inject
operator-supplied credentials at runtime. Grant the initializer the
privileges needed to create objects in the dedicated schema. The running
application needs access to its data and the ability to read the version
marker. Keep schema creation privileges with the initializer. Approving and
adding the PostgreSQL driver is a gate for the later implementation under
[repository dependency policy](../../../AGENTS.md#dependencies).

## Initialize an empty schema once

1. Start a single initializer with exclusive access to the target schema,
   before application replicas can start. Verify connectivity, the selected
   database and schema, and that the schema has no existing objects or
   version marker. Stop if these conditions cannot be verified.
2. Run Hibernate create-only generation for the application's mapped schema.
   Treat each generation error as a failure. Run Hibernate validation against
   the resulting schema and verify required invariants that validation may
   miss, including the user and client identity constraints.
3. Commit version `1` last in a schema marker created by Hibernate. A fresh
   connection must be able to read the marker before the initializer reports
   success. In the later implementation, enforce one canonical marker and
   reject missing, malformed or conflicting records.
4. Release the application startup gate only after initialization succeeds.
   If a failure leaves objects without a valid marker, keep them for
   diagnosis. An initializer retry rechecks the schema and refuses a
   nonempty target.

## Validate on every normal start

Check connectivity and read the schema marker before bootstrap and before
serving the Admin API. Require version `1`, Hibernate `validate` and the
required invariants. Use the same version gate after connectivity returns.
Reach readiness only after these checks and normal bootstrap succeed. The
deployment must keep Admin API traffic behind the readiness gate.

Treat unreachable PostgreSQL as unready and retry validation once
connectivity returns. An empty schema awaiting initialization, a partial or
unversioned nonempty schema, an unsupported version and a structural mismatch
all fail closed. Normal startup does no schema creation, updates or data
cleanup. Return a sanitized readiness reason such as database unavailable,
version missing, version mismatch or schema validation failed. A version
mismatch may identify the expected and observed numeric versions. Omit
credentials, connection strings, SQL bind values and data rows from
diagnostics and readiness output.

## Compatibility and recovery

Version `1` supports same-schema restarts with a matching application
release. This MVP has no automatic path between different schema versions
or from development H2 data. An automatic Hibernate `update` would change
existing data structures before compatibility can be established. Hibernate
`create` can recreate the schema. A writable path dedicated to verified
first installation keeps those risks out of normal startup. A checked-in
migration tool and migration scripts fall outside the repository DDL and
dependency rules.

Before a later upgrade, back up PostgreSQL and rehearse a restore into a
separate volume. Start the matching application release with the restore,
validate the version and schema, and verify fixture users and clients
through the Admin API before considering cutover. Retain the original volume
until recovery is verified. For a failed initialization, preserve and inspect
the failed volume. Restore a known good backup or use a separately
provisioned empty volume for a deliberate fresh installation. Avoid
normal-start repair of incompatible data.

## Runtime acceptance for the deployment task

| Scenario | Procedure and expected result |
| --- | --- |
| Empty PostgreSQL schema | Start the single initializer on a new named volume. Observe schema validation and a committed version `1`. The app becomes ready only after normal validation and bootstrap. Create a test user and client through the Admin API and capture their returned IDs. |
| Same-volume restart | Replace the application and database containers while retaining the named volume. Confirm the application starts in validation mode and the same user and client IDs and non-secret fixture attributes are returned. |
| Partial or unversioned nonempty schema | Stop a test initializer before the marker is committed. A second initializer refuses the populated target and normal startup stays unready. Observe existing objects and fixture data remain intact. |
| Unsupported version or invalid schema | In disposable fixtures set an unsupported marker or provide a supported marker with incompatible structure. Observe separate credential-free diagnostics, no ready Admin API and no changes to the fixtures. |
| PostgreSQL unreachable | Stop the database or use an unreachable test address. Verify unready status and unavailable Admin API. Restore connectivity and observe readiness only after version and schema validation and bootstrap pass. |
| Restore to a separate volume | Restore the test backup into a second named volume. Start the matching release, confirm version and fixture IDs, and verify the source volume remains available. |
| H2 development and tests | Launch the documented development path and run the test suite. Confirm H2 still serves these uses and PostgreSQL runtime acceptance is recorded separately. |

Record the Compose commands, image and application revisions, readiness
results, version and sanitized fixture IDs in the implementation PR. This
ADR defines the design and acceptance gates. Compose wiring, implementation
and PostgreSQL runtime evidence belong to the subsequent deployment task.
